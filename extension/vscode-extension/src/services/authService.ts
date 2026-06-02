import * as vscode from 'vscode';
import axios from 'axios';

/**
 * AuthService — handles login, token storage, and retrieval.
 * Tokens are stored securely in VS Code's SecretStorage (OS keychain).
 */
export class AuthService {
    private static readonly TOKEN_KEY = 'codepulse.authToken';

    constructor(private readonly secrets: vscode.SecretStorage) {}

    /**
     * Login with email & password. Stores the JWT in SecretStorage.
     */
    async login(email: string, password: string): Promise<void> {
        const serverUrl = this.getServerUrl();
        const response = await axios.post(`${serverUrl}/api/auth/login`, { email, password });
        const token: string = response.data?.data?.token;
        if (!token) {
            throw new Error('No token received from server.');
        }
        await this.secrets.store(AuthService.TOKEN_KEY, token);
    }

    /**
     * Retrieve the stored JWT token, or undefined if not logged in.
     */
    async getToken(): Promise<string | undefined> {
        return this.secrets.get(AuthService.TOKEN_KEY);
    }

    /**
     * Remove the stored JWT token (logout).
     */
    async logout(): Promise<void> {
        await this.secrets.delete(AuthService.TOKEN_KEY);
    }

    /**
     * Get the configured server URL from VS Code settings.
     * Defaults to http://localhost:8080.
     */
    getServerUrl(): string {
        return vscode.workspace.getConfiguration('codepulse').get<string>('serverUrl', 'http://localhost:8080');
    }
}
