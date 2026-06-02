import * as vscode from 'vscode';
import { AuthService } from './services/authService';
import { ApiService } from './services/apiService';
import { ActivityTracker } from './trackers/activityTracker';

let activityTracker: ActivityTracker | undefined;

/**
 * Called when the extension is first activated.
 */
export async function activate(context: vscode.ExtensionContext): Promise<void> {
    console.log('[CodePulse AI] Extension activating...');

    const authService = new AuthService(context.secrets);
    const apiService  = new ApiService(authService);

    // Register commands
    context.subscriptions.push(
        vscode.commands.registerCommand('codepulse.login', () => handleLogin(authService)),
        vscode.commands.registerCommand('codepulse.logout', () => handleLogout(authService, context)),
        vscode.commands.registerCommand('codepulse.showStatus', () => handleShowStatus(authService)),
    );

    // Start tracking if already logged in
    const token = await authService.getToken();
    if (token) {
        startTracking(context, apiService);
        vscode.window.setStatusBarMessage('$(zap) CodePulse AI: Active', 3000);
    } else {
        vscode.window.showInformationMessage(
            'CodePulse AI: Please login to start tracking.',
            'Login'
        ).then(action => {
            if (action === 'Login') {
                handleLogin(authService);
            }
        });
    }

    console.log('[CodePulse AI] Extension activated.');
}

/**
 * Called when the extension is deactivated.
 */
export function deactivate(): void {
    activityTracker?.dispose();
    console.log('[CodePulse AI] Extension deactivated.');
}

// ---- Helpers ----

async function handleLogin(authService: AuthService): Promise<void> {
    const email = await vscode.window.showInputBox({
        prompt: 'Enter your CodePulse AI email',
        placeHolder: 'you@example.com',
        ignoreFocusOut: true,
    });
    if (!email) { return; }

    const password = await vscode.window.showInputBox({
        prompt: 'Enter your CodePulse AI password',
        password: true,
        ignoreFocusOut: true,
    });
    if (!password) { return; }

    try {
        await authService.login(email, password);
        vscode.window.showInformationMessage('$(check) CodePulse AI: Logged in successfully!');
    } catch (err) {
        vscode.window.showErrorMessage(`CodePulse AI: Login failed — ${(err as Error).message}`);
    }
}

async function handleLogout(authService: AuthService, context: vscode.ExtensionContext): Promise<void> {
    await authService.logout();
    activityTracker?.dispose();
    activityTracker = undefined;
    vscode.window.showInformationMessage('CodePulse AI: Logged out.');
}

async function handleShowStatus(authService: AuthService): Promise<void> {
    const token = await authService.getToken();
    if (token) {
        vscode.window.showInformationMessage('$(zap) CodePulse AI: Tracking is active.');
    } else {
        vscode.window.showWarningMessage('CodePulse AI: Not logged in. Use "CodePulse AI: Login" command.');
    }
}

function startTracking(context: vscode.ExtensionContext, apiService: ApiService): void {
    activityTracker = new ActivityTracker(apiService);
    activityTracker.start(context);
}
