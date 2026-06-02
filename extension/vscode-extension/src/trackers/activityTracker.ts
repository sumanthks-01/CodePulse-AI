import * as vscode from 'vscode';
import * as path from 'path';
import { ApiService, ActivityEvent } from '../services/apiService';

/**
 * ActivityTracker — listens to VS Code events and sends them to the backend.
 *
 * Tracked events:
 *  - onDidSaveTextDocument  → FILE_SAVE
 *  - onDidOpenTextDocument  → FILE_OPEN
 *  - onDidStartDebugSession → DEBUG_START
 *  - onDidTerminateDebugSession → DEBUG_STOP
 *  - Heartbeat interval     → HEARTBEAT (every N seconds of active editing)
 */
export class ActivityTracker {
    private disposables: vscode.Disposable[] = [];
    private heartbeatTimer: NodeJS.Timeout | undefined;
    private lastEventTime: number = 0;

    constructor(private readonly apiService: ApiService) {}

    start(context: vscode.ExtensionContext): void {
        const config = vscode.workspace.getConfiguration('codepulse');
        const heartbeatSeconds = config.get<number>('heartbeatInterval', 120);

        // FILE_SAVE
        this.disposables.push(
            vscode.workspace.onDidSaveTextDocument((doc) => {
                this.sendEvent({
                    eventType: 'FILE_SAVE',
                    ...this.extractDocInfo(doc),
                });
            })
        );

        // FILE_OPEN
        this.disposables.push(
            vscode.workspace.onDidOpenTextDocument((doc) => {
                if (doc.uri.scheme !== 'file') { return; }
                this.sendEvent({
                    eventType: 'FILE_OPEN',
                    ...this.extractDocInfo(doc),
                });
            })
        );

        // DEBUG_START
        this.disposables.push(
            vscode.debug.onDidStartDebugSession((session) => {
                this.sendEvent({
                    eventType: 'DEBUG_START',
                    projectName: session.workspaceFolder?.name,
                });
            })
        );

        // DEBUG_STOP
        this.disposables.push(
            vscode.debug.onDidTerminateDebugSession((session) => {
                this.sendEvent({
                    eventType: 'DEBUG_STOP',
                    projectName: session.workspaceFolder?.name,
                });
            })
        );

        // HEARTBEAT — only fires if there was recent activity
        this.heartbeatTimer = setInterval(() => {
            const now = Date.now();
            const idleMs = now - this.lastEventTime;
            if (this.lastEventTime > 0 && idleMs < heartbeatSeconds * 1000 * 3) {
                const activeEditor = vscode.window.activeTextEditor;
                if (activeEditor) {
                    this.sendEvent({
                        eventType: 'HEARTBEAT',
                        ...this.extractDocInfo(activeEditor.document),
                    });
                }
            }
        }, heartbeatSeconds * 1000);

        // Register all disposables with the extension context
        context.subscriptions.push(...this.disposables);
    }

    dispose(): void {
        this.disposables.forEach(d => d.dispose());
        this.disposables = [];
        if (this.heartbeatTimer) {
            clearInterval(this.heartbeatTimer);
            this.heartbeatTimer = undefined;
        }
    }

    // ---- Private helpers ----

    private sendEvent(event: ActivityEvent): void {
        this.lastEventTime = Date.now();
        const enabled = vscode.workspace.getConfiguration('codepulse').get<boolean>('enabled', true);
        if (!enabled) { return; }

        this.apiService.sendActivityEvent(event).catch((err) => {
            // Log silently — don't interrupt the developer's flow
            console.warn('[CodePulse AI] Failed to send event:', err?.message);
        });
    }

    private extractDocInfo(doc: vscode.TextDocument): Partial<ActivityEvent> {
        const workspaceFolder = vscode.workspace.getWorkspaceFolder(doc.uri);
        return {
            language:    doc.languageId,
            filePath:    doc.uri.fsPath,
            fileName:    path.basename(doc.uri.fsPath),
            projectName: workspaceFolder?.name,
            lineCount:   doc.lineCount,
        };
    }
}
