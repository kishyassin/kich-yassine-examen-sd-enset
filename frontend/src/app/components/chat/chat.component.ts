import { CommonModule } from '@angular/common';
import { Component, OnDestroy, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';
import { ChatMessage } from '../../models/bank.models';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="card">
      <h2>AI Assistant (MCP Stream via Gateway)</h2>

      <div class="quick-prompts">
        <button type="button" class="secondary" (click)="ask('List all beneficiaries')">
          List all beneficiaries
        </button>
        <button type="button" class="secondary" (click)="ask('Show all transfers and their status')">
          Show all transfers
        </button>
      </div>

      <div class="chat-box">
        @for (m of messages(); track $index) {
          <div class="msg" [class]="m.sender">{{ m.text || (loading() && m.sender === 'bot' ? 'Thinking...' : '') }}</div>
        } @empty {
          <div style="color:#64748b;font-size:13px;">
            Ask anything about your beneficiaries or transfers.
          </div>
        }
      </div>

      <form class="chat-input-row" (ngSubmit)="send()">
        <input
          [(ngModel)]="prompt"
          name="prompt"
          placeholder="Ask the banking assistant..."
          [disabled]="loading()"
          required
        />
        <button type="submit" [disabled]="loading()">Send</button>
      </form>
    </div>
  `
})
export class ChatComponent implements OnDestroy {
  private readonly api = inject(ApiService);
  private streamSub?: Subscription;

  messages = signal<ChatMessage[]>([]);
  loading = signal(false);
  prompt = '';

  ask(text: string): void {
    this.prompt = text;
    this.send();
  }

  send(): void {
    const text = this.prompt.trim();
    if (!text || this.loading()) return;

    this.messages.update((list) => [
      ...list,
      { sender: 'user', text },
      { sender: 'bot', text: '' }
    ]);
    this.prompt = '';
    this.loading.set(true);

    this.streamSub?.unsubscribe();
    this.streamSub = this.api.chatStream(text).subscribe({
      next: (chunk) => {
        this.messages.update((list) => {
          const updated = [...list];
          const last = updated[updated.length - 1];
          if (last && last.sender === 'bot') {
            updated[updated.length - 1] = { ...last, text: last.text + chunk };
          }
          return updated;
        });
      },
      error: (err) => {
        this.messages.update((list) => {
          const updated = [...list];
          const last = updated[updated.length - 1];
          if (last && last.sender === 'bot' && !last.text) {
            updated[updated.length - 1] = { ...last, text: 'Error: ' + err.message };
          }
          return updated;
        });
        this.loading.set(false);
      },
      complete: () => {
        this.loading.set(false);
      }
    });
  }

  ngOnDestroy(): void {
    this.streamSub?.unsubscribe();
  }
}
