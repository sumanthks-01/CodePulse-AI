import axios, { AxiosInstance } from 'axios';
import { AuthService } from './authService';

export interface ActivityEvent {
    eventType: 'FILE_OPEN' | 'FILE_SAVE' | 'DEBUG_START' | 'DEBUG_STOP' | 'HEARTBEAT';
    language?: string;
    filePath?: string;
    fileName?: string;
    projectName?: string;
    lineCount?: number;
}

/**
 * ApiService — sends activity events to the CodePulse backend.
 * Reads the server URL from VS Code configuration (no hardcoded URLs).
 */
export class ApiService {
    private client: AxiosInstance;

    constructor(private readonly authService: AuthService) {
        this.client = axios.create({ timeout: 10000 });
    }

    /**
     * Send a coding activity event to the backend.
     */
    async sendActivityEvent(event: ActivityEvent): Promise<void> {
        const token = await this.authService.getToken();
        if (!token) {
            return; // Not logged in — silently skip
        }
        const serverUrl = this.authService.getServerUrl();
        await this.client.post(
            `${serverUrl}/api/activity/event`,
            event,
            { headers: { Authorization: `Bearer ${token}` } }
        );
    }
}
