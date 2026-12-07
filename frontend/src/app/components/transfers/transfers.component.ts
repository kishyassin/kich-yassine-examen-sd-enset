import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  Beneficiary,
  CreateTransferRequest,
  Transfer,
  TransferStatus
} from '../../models/bank.models';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-transfers',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="card">
      <h2>New Transfer</h2>
      <form class="form-grid" (ngSubmit)="create()">
        <div>
          <label>Beneficiary</label>
          <select [(ngModel)]="form.beneficiaryId" name="beneficiaryId" required>
            <option value="" disabled>Select beneficiary...</option>
            @for (b of beneficiaries(); track b.id) {
              <option [value]="b.id">{{ b.nom }} {{ b.prenom }} ({{ b.rib }})</option>
            }
          </select>
        </div>
        <div>
          <label>Source RIB</label>
          <input [(ngModel)]="form.sourceRib" name="sourceRib" required placeholder="007780000011112222333344" />
        </div>
        <div>
          <label>Amount (&gt; 100 DH)</label>
          <input [(ngModel)]="form.montant" name="montant" type="number" min="1" required />
        </div>
        <div>
          <label>Type</label>
          <select [(ngModel)]="form.type" name="type">
            <option value="NORMAL">NORMAL</option>
            <option value="INSTANTANE">INSTANTANE</option>
          </select>
        </div>
        <div>
          <label>Description</label>
          <input [(ngModel)]="form.description" name="description" required placeholder="Monthly transfer" />
        </div>
        <div>
          <button type="submit">Create Transfer</button>
        </div>
      </form>
    </div>

    @if (feedback()) {
      <div class="alert" [class.error]="isError()" [class.ok]="!isError()">
        {{ feedback() }}
      </div>
    }

    <div class="card">
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">
        <h2 style="margin:0;">Transfers</h2>
        <button class="secondary" (click)="loadTransfers()">Refresh</button>
      </div>
      <table>
        <thead>
          <tr>
            <th>Beneficiary</th>
            <th>Source RIB</th>
            <th>Amount</th>
            <th>Type</th>
            <th>Status</th>
            <th>Description</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          @for (t of transfers(); track t.id) {
            <tr>
              <td>{{ beneficiaryName(t.beneficiaryId) }}</td>
              <td><code>{{ t.sourceRib }}</code></td>
              <td>{{ t.montant }} DH</td>
              <td>{{ t.type }}</td>
              <td><span class="badge" [class]="t.status">{{ t.status }}</span></td>
              <td>{{ t.description }}</td>
              <td class="actions">
                @if (t.status === 'PENDING') {
                  <button class="success" (click)="changeStatus(t.id, 'EXECUTED')">Execute</button>
                  <button class="warning" (click)="changeStatus(t.id, 'REJECTED')">Reject</button>
                  <button class="danger" (click)="changeStatus(t.id, 'CANCELED')">Cancel</button>
                }
                <button class="secondary" (click)="viewEvents(t.id)">Events</button>
              </td>
            </tr>
          } @empty {
            <tr>
              <td colspan="7">No transfers found.</td>
            </tr>
          }
        </tbody>
      </table>
    </div>

    @if (eventsJson()) {
      <div class="card">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;">
          <h2 style="margin:0;">Event Store Stream</h2>
          <button class="secondary" (click)="eventsJson.set('')">Close</button>
        </div>
        <pre>{{ eventsJson() }}</pre>
      </div>
    }
  `
})
export class TransfersComponent implements OnInit {
  private readonly api = inject(ApiService);

  transfers = signal<Transfer[]>([]);
  beneficiaries = signal<Beneficiary[]>([]);
  feedback = signal('');
  isError = signal(false);
  eventsJson = signal('');

  form: CreateTransferRequest = {
    beneficiaryId: '',
    sourceRib: '007780000011112222333344',
    montant: 500,
    description: '',
    type: 'NORMAL'
  };

  ngOnInit(): void {
    this.api.getBeneficiaries().subscribe({
      next: (res) => {
        const list = res.beneficiaries ?? [];
        this.beneficiaries.set(list);
        if (list.length > 0 && !this.form.beneficiaryId) {
          this.form.beneficiaryId = list[0].id;
        }
      }
    });
    this.loadTransfers();
  }

  loadTransfers(): void {
    this.api.getTransfers().subscribe({
      next: (res) => this.transfers.set(res.transfers ?? []),
      error: (err) => this.showMessage('Error loading transfers: ' + err.message, true)
    });
  }

  create(): void {
    this.api.createTransfer(this.form).subscribe({
      next: (res) => {
        if (res.startsWith('Error:')) {
          this.showMessage(res, true);
          return;
        }
        this.showMessage(`Created transfer (${res})`, false);
        this.form.description = '';
        setTimeout(() => this.loadTransfers(), 350);
      },
      error: (err) => this.showMessage('Error: ' + err.message, true)
    });
  }

  changeStatus(id: string, status: TransferStatus): void {
    this.api.updateTransferStatus(id, status).subscribe({
      next: (res) => {
        if (res.startsWith('Error:')) {
          this.showMessage(res, true);
          return;
        }
        this.showMessage(`Transfer updated to ${status}`, false);
        setTimeout(() => this.loadTransfers(), 350);
      },
      error: (err) => this.showMessage('Error: ' + err.message, true)
    });
  }

  viewEvents(id: string): void {
    this.api.getTransferEvents(id).subscribe({
      next: (events) => this.eventsJson.set(JSON.stringify(events, null, 2)),
      error: (err) => this.showMessage('Error loading events: ' + err.message, true)
    });
  }

  beneficiaryName(id: string): string {
    const match = this.beneficiaries().find((b) => b.id === id);
    return match ? `${match.nom} ${match.prenom}` : id;
  }

  private showMessage(msg: string, error: boolean): void {
    this.feedback.set(msg);
    this.isError.set(error);
  }
}
