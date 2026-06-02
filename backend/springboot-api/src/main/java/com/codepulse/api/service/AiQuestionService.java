package com.codepulse.api.service;

import com.codepulse.api.dto.question.GenerateQuestionRequest;
import com.codepulse.api.dto.question.QuestionDto;
import com.codepulse.api.dto.question.UpdateQuestionRequest;
import com.codepulse.api.entity.Question;
import com.codepulse.api.entity.User;
import com.codepulse.api.entity.UserSettings;
import com.codepulse.api.exception.ResourceNotFoundException;
import com.codepulse.api.repository.QuestionRepository;
import com.codepulse.api.repository.UserRepository;
import com.codepulse.api.repository.UserSettingsRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * AiQuestionService — generates coding practice questions using the user's
 * configured AI provider (Gemini, OpenAI, Anthropic, or any OpenAI-compatible).
 *
 * The AI is prompted to return a strict JSON object which is then parsed
 * and saved to the database.
 */
@Service
public class AiQuestionService {

    private static final Logger log = LoggerFactory.getLogger(AiQuestionService.class);

    private static final String SYSTEM_PROMPT = """
            You are a coding interview question generator. Generate a single coding question.
            Return ONLY a valid JSON object (no markdown, no extra text) with exactly these fields:
            {
              "title": "short title of the question",
              "description": "full problem description with constraints",
              "hints": "1-2 helpful hints without giving away the solution",
              "exampleInput": "example input",
              "exampleOutput": "expected output for the example input"
            }
            """;

    private final UserRepository userRepository;
    private final UserSettingsRepository settingsRepository;
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public AiQuestionService(UserRepository userRepository,
                              UserSettingsRepository settingsRepository,
                              QuestionRepository questionRepository,
                              ObjectMapper objectMapper) {
        this.userRepository   = userRepository;
        this.settingsRepository = settingsRepository;
        this.questionRepository = questionRepository;
        this.objectMapper     = objectMapper;
        this.httpClient       = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    /**
     * Generate a question using the user's configured AI provider and save it.
     */
    @Transactional
    public QuestionDto generate(String email, GenerateQuestionRequest request) throws Exception {
        User user = findUser(email);
        UserSettings settings = settingsRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No AI settings configured. Please add your API key in Settings."));

        if (!StringUtils.hasText(settings.getAiApiKey())) {
            throw new IllegalArgumentException(
                    "AI API key not configured. Please add your API key in Settings → AI Provider.");
        }

        String userPrompt = buildUserPrompt(request);
        String rawJson    = callAiProvider(settings, userPrompt);
        Question question = parseAndSave(rawJson, user, request, settings.getAiProvider());

        return QuestionDto.from(question);
    }

    /** Get paginated list of questions for a user. */
    public Page<QuestionDto> getQuestions(String email, String status, String difficulty, int page, int size) {
        User user = findUser(email);
        PageRequest pageable = PageRequest.of(page, Math.min(size, 50));

        Page<Question> questions;
        if (StringUtils.hasText(status)) {
            questions = questionRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                    user.getId(), Question.Status.valueOf(status.toUpperCase()), pageable);
        } else if (StringUtils.hasText(difficulty)) {
            questions = questionRepository.findByUserIdAndDifficultyOrderByCreatedAtDesc(
                    user.getId(), Question.Difficulty.valueOf(difficulty.toUpperCase()), pageable);
        } else {
            questions = questionRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
        }
        return questions.map(QuestionDto::from);
    }

    /** Get a single question by ID. */
    public QuestionDto getQuestion(String email, Long questionId) {
        User user = findUser(email);
        Question q = questionRepository.findByIdAndUserId(questionId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found."));
        return QuestionDto.from(q);
    }

    /** Update status or save user's solution. */
    @Transactional
    public QuestionDto updateQuestion(String email, Long questionId, UpdateQuestionRequest request) {
        User user = findUser(email);
        Question q = questionRepository.findByIdAndUserId(questionId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found."));

        if (request.getStatus() != null) {
            q.setStatus(request.getStatus());
            if (request.getStatus() == Question.Status.SOLVED && q.getSolvedAt() == null) {
                q.setSolvedAt(LocalDateTime.now());
            }
        }
        if (request.getUserSolution() != null) {
            q.setUserSolution(request.getUserSolution());
        }
        return QuestionDto.from(questionRepository.save(q));
    }

    // ========================================================
    // Private: AI provider routing
    // ========================================================

    private String callAiProvider(UserSettings settings, String userPrompt) throws Exception {
        return switch (settings.getAiProvider()) {
            case "gemini"           -> callGemini(settings, userPrompt);
            case "anthropic"        -> callAnthropic(settings, userPrompt);
            case "openai",
                 "openai_compatible" -> callOpenAiCompatible(settings, userPrompt);
            default                 -> callOpenAiCompatible(settings, userPrompt);
        };
    }

    // ── Gemini ───────────────────────────────────────────────
    private String callGemini(UserSettings settings, String userPrompt) throws Exception {
        String model   = StringUtils.hasText(settings.getAiModel()) ? settings.getAiModel() : "gemini-2.0-flash";
        String url     = "https://generativelanguage.googleapis.com/v1beta/models/"
                         + model + ":generateContent?key=" + settings.getAiApiKey();

        ObjectNode body = objectMapper.createObjectNode();
        ArrayNode contents = body.putArray("contents");
        ObjectNode content  = contents.addObject();
        ArrayNode parts     = content.putArray("parts");
        parts.addObject().put("text", SYSTEM_PROMPT + "\n\n" + userPrompt);

        // Request JSON output
        ObjectNode genConfig = body.putObject("generationConfig");
        genConfig.put("responseMimeType", "application/json");

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .timeout(Duration.ofSeconds(60))
                .build();

        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        validateHttpStatus(resp.statusCode(), resp.body(), "Gemini");

        JsonNode root = objectMapper.readTree(resp.body());
        return root.path("candidates").get(0)
                   .path("content").path("parts").get(0)
                   .path("text").asText();
    }

    // ── OpenAI / OpenAI-compatible ────────────────────────────
    private String callOpenAiCompatible(UserSettings settings, String userPrompt) throws Exception {
        String model   = StringUtils.hasText(settings.getAiModel()) ? settings.getAiModel() : "gpt-4o";
        String baseUrl = "openai".equals(settings.getAiProvider())
                ? "https://api.openai.com/v1"
                : (StringUtils.hasText(settings.getAiBaseUrl()) ? settings.getAiBaseUrl().stripTrailing() : "https://api.openai.com/v1");

        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", model);
        body.put("temperature", 0.7);

        ArrayNode messages = body.putArray("messages");
        messages.addObject().put("role", "system").put("content", SYSTEM_PROMPT);
        messages.addObject().put("role", "user").put("content", userPrompt);

        // Request JSON output where supported
        ObjectNode responseFormat = body.putObject("response_format");
        responseFormat.put("type", "json_object");

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + settings.getAiApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .timeout(Duration.ofSeconds(60))
                .build();

        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        validateHttpStatus(resp.statusCode(), resp.body(), "OpenAI-compatible");

        JsonNode root = objectMapper.readTree(resp.body());
        return root.path("choices").get(0).path("message").path("content").asText();
    }

    // ── Anthropic Claude ──────────────────────────────────────
    private String callAnthropic(UserSettings settings, String userPrompt) throws Exception {
        String model = StringUtils.hasText(settings.getAiModel()) ? settings.getAiModel() : "claude-3-5-sonnet-20241022";

        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", model);
        body.put("max_tokens", 1024);
        body.put("system", SYSTEM_PROMPT);

        ArrayNode messages = body.putArray("messages");
        messages.addObject().put("role", "user").put("content", userPrompt);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://api.anthropic.com/v1/messages"))
                .header("Content-Type", "application/json")
                .header("x-api-key", settings.getAiApiKey())
                .header("anthropic-version", "2023-06-01")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .timeout(Duration.ofSeconds(60))
                .build();

        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        validateHttpStatus(resp.statusCode(), resp.body(), "Anthropic");

        JsonNode root = objectMapper.readTree(resp.body());
        return root.path("content").get(0).path("text").asText();
    }

    // ── Helpers ───────────────────────────────────────────────

    private String buildUserPrompt(GenerateQuestionRequest request) {
        String lang = StringUtils.hasText(request.getLanguage()) ? request.getLanguage() : "any language";
        return String.format(
                "Generate a %s difficulty coding question about: %s. Use %s for code examples.",
                request.getDifficulty().name().toLowerCase(),
                request.getTopic(),
                lang);
    }

    private Question parseAndSave(String rawJson, User user, GenerateQuestionRequest request, String provider)
            throws Exception {
        // Strip markdown code fences if present
        String json = rawJson.trim();
        if (json.startsWith("```")) {
            json = json.replaceAll("^```[a-zA-Z]*\\s*", "").replaceAll("```\\s*$", "").trim();
        }

        JsonNode node = objectMapper.readTree(json);

        Question q = Question.builder()
                .user(user)
                .difficulty(request.getDifficulty())
                .topic(request.getTopic())
                .title(node.path("title").asText("Untitled Question"))
                .description(node.path("description").asText(""))
                .hints(node.path("hints").asText(null))
                .exampleInput(node.path("exampleInput").asText(null))
                .exampleOutput(node.path("exampleOutput").asText(null))
                .aiProviderUsed(provider)
                .status(Question.Status.UNSOLVED)
                .build();

        return questionRepository.save(q);
    }

    private void validateHttpStatus(int status, String body, String provider) {
        if (status < 200 || status >= 300) {
            log.error("{} API error {}: {}", provider, status, body);
            String msg = switch (status) {
                case 401 -> "Invalid API key for " + provider + ". Please check your settings.";
                case 429 -> provider + " rate limit reached. Please try again in a moment.";
                case 400 -> provider + " bad request: " + body;
                default  -> provider + " API error (" + status + "). Please try again.";
            };
            throw new IllegalArgumentException(msg);
        }
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }
}
