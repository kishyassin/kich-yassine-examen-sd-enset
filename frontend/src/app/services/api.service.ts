import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AllBeneficiariesResponse,
  AllTransfersResponse,
  BeneficiaryRequest,
  CreateTransferRequest,
  TransferStatus
} from '../models/bank.models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly gatewayUrl = 'http://localhost:8080/api';

  // --- Beneficiary Service ---
  getBeneficiaries(): Observable<AllBeneficiariesResponse> {
    return this.http.get<AllBeneficiariesResponse>(`${this.gatewayUrl}/beneficiary-service/query`);
  }

  createBeneficiary(dto: BeneficiaryRequest): Observable<string> {
    return this.http.post(`${this.gatewayUrl}/beneficiary-service/command/create`, dto, {
      responseType: 'text'
    });
  }

  updateBeneficiary(id: string, dto: BeneficiaryRequest): Observable<string> {
    return this.http.put(`${this.gatewayUrl}/beneficiary-service/command/update/${id}`, dto, {
      responseType: 'text'
    });
  }

  deleteBeneficiary(id: string): Observable<string> {
    return this.http.delete(`${this.gatewayUrl}/beneficiary-service/command/delete/${id}`, {
      responseType: 'text'
    });
  }

  getBeneficiaryEvents(id: string): Observable<unknown[]> {
    return this.http.get<unknown[]>(`${this.gatewayUrl}/beneficiary-service/command/events/${id}`);
  }

  // --- Transfer Service ---
  getTransfers(): Observable<AllTransfersResponse> {
    return this.http.get<AllTransfersResponse>(`${this.gatewayUrl}/transfer-service/query`);
  }

  getTransfersByBeneficiary(beneficiaryId: string): Observable<AllTransfersResponse> {
    return this.http.get<AllTransfersResponse>(
      `${this.gatewayUrl}/transfer-service/query/beneficiary/${beneficiaryId}`
    );
  }

  createTransfer(dto: CreateTransferRequest): Observable<string> {
    return this.http.post(`${this.gatewayUrl}/transfer-service/command/create`, dto, {
      responseType: 'text'
    });
  }

  updateTransferStatus(id: string, status: TransferStatus): Observable<string> {
    return this.http.put(
      `${this.gatewayUrl}/transfer-service/command/update-status/${id}`,
      { status },
      { responseType: 'text' }
    );
  }

  getTransferEvents(id: string): Observable<unknown[]> {
    return this.http.get<unknown[]>(`${this.gatewayUrl}/transfer-service/command/events/${id}`);
  }

  // --- Chat Bot Service (MCP) ---
  chat(message: string, conversationId = 'web-ui'): Observable<string> {
    const params = new HttpParams()
      .set('message', message)
      .set('conversationId', conversationId);
    return this.http.get(`${this.gatewayUrl}/chat-bot-service/chat`, {
      params,
      responseType: 'text'
    });
  }

  chatStream(message: string, conversationId = 'web-ui'): Observable<string> {
    const query = new URLSearchParams({ message, conversationId }).toString();
    const url = `${this.gatewayUrl}/chat-bot-service/chatStream?${query}`;

    return new Observable<string>((observer) => {
      const controller = new AbortController();

      (async () => {
        try {
          const response = await fetch(url, {
            headers: { Accept: 'text/event-stream' },
            signal: controller.signal
          });
          if (!response.ok || !response.body) {
            throw new Error(`HTTP ${response.status}`);
          }

          const reader = response.body.getReader();
          const decoder = new TextDecoder();
          let buffer = '';

          while (true) {
            const { value, done } = await reader.read();
            if (done) break;

            buffer += decoder.decode(value, { stream: true });
            const blocks = buffer.split(/\r?\n\r?\n/);
            buffer = blocks.pop() ?? '';

            for (const block of blocks) {
              const dataLines = block
                .split(/\r?\n/)
                .filter((line) => line.startsWith('data:'))
                .map((line) => line.slice(5));
              if (dataLines.length > 0) {
                observer.next(dataLines.join('\n'));
              }
            }
          }

          if (buffer.startsWith('data:')) {
            observer.next(buffer.slice(5));
          }
          observer.complete();
        } catch (err: unknown) {
          if ((err as { name?: string })?.name !== 'AbortError') {
            observer.error(err);
          }
        }
      })();

      return () => controller.abort();
    });
  }
}
