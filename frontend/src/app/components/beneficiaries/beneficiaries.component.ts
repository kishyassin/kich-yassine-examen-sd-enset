import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Beneficiary, BeneficiaryRequest } from '../../models/bank.models';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-beneficiaries',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="card">
      <h2>{{ editingId() ? 'Edit Beneficiary' : 'New Beneficiary' }}</h2>
      <form class="form-grid" (ngSubmit)="save()">
        <div>
          <label>Last Name (Nom)</label>
          <input [(ngModel)]="form.nom" name="nom" required placeholder="Alami" />
        </div>
        <div>
          <label>First Name (Prénom)</label>
          <input [(ngModel)]="form.prenom" name="prenom" required placeholder="Sara" />
        </div>
        <div>
          <label>RIB (24 digits)</label>
          <input [(ngModel)]="form.rib" name="rib" required placeholder="230780123456789012345678" />
        </div>
        <div>
          <label>Type</label>
          <select [(ngModel)]="form.type" name="type">
            <option value="PHYSIQUE">PHYSIQUE</option>
            <option value="MORALE">MORALE</option>
          </select>
        </div>
        <div class="actions">
          <button type="submit">{{ editingId() ? 'Update' : 'Create' }}</button>
          @if (editingId()) {
            <button type="button" class="secondary" (click)="resetForm()">Cancel</button>
          }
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
        <h2 style="margin:0;">Beneficiaries</h2>
        <button class="secondary" (click)="load()">Refresh</button>
      </div>
      <table>
        <thead>
          <tr>
            <th>Nom</th>
            <th>Prénom</th>
            <th>RIB</th>
            <th>Type</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          @for (b of beneficiaries(); track b.id) {
            <tr>
              <td>{{ b.nom }}</td>
              <td>{{ b.prenom }}</td>
              <td><code>{{ b.rib }}</code></td>
              <td>{{ b.type }}</td>
              <td class="actions">
                <button class="secondary" (click)="edit(b)">Edit</button>
                <button (click)="viewEvents(b.id)">Events</button>
                <button class="danger" (click)="remove(b.id)">Delete</button>
              </td>
            </tr>
          } @empty {
            <tr>
              <td colspan="5">No beneficiaries found.</td>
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
export class BeneficiariesComponent implements OnInit {
  private readonly api = inject(ApiService);

  beneficiaries = signal<Beneficiary[]>([]);
  editingId = signal<string | null>(null);
  feedback = signal('');
  isError = signal(false);
  eventsJson = signal('');

  form: BeneficiaryRequest = {
    nom: '',
    prenom: '',
    rib: '',
    type: 'PHYSIQUE'
  };

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.getBeneficiaries().subscribe({
      next: (res) => this.beneficiaries.set(res.beneficiaries ?? []),
      error: (err) => this.showMessage('Error loading beneficiaries: ' + err.message, true)
    });
  }

  save(): void {
    const id = this.editingId();
    const request$ = id
      ? this.api.updateBeneficiary(id, this.form)
      : this.api.createBeneficiary(this.form);

    request$.subscribe({
      next: (res) => {
        if (res.startsWith('Error:')) {
          this.showMessage(res, true);
          return;
        }
        this.showMessage(id ? `Updated beneficiary (${id})` : `Created beneficiary (${res})`, false);
        this.resetForm();
        setTimeout(() => this.load(), 350);
      },
      error: (err) => this.showMessage('Error: ' + err.message, true)
    });
  }

  edit(b: Beneficiary): void {
    this.editingId.set(b.id);
    this.form = { nom: b.nom, prenom: b.prenom, rib: b.rib, type: b.type };
  }

  remove(id: string): void {
    this.api.deleteBeneficiary(id).subscribe({
      next: (res) => {
        if (res.startsWith('Error:')) {
          this.showMessage(res, true);
          return;
        }
        this.showMessage(`Deleted beneficiary (${id})`, false);
        setTimeout(() => this.load(), 350);
      },
      error: (err) => this.showMessage('Error: ' + err.message, true)
    });
  }

  viewEvents(id: string): void {
    this.api.getBeneficiaryEvents(id).subscribe({
      next: (events) => this.eventsJson.set(JSON.stringify(events, null, 2)),
      error: (err) => this.showMessage('Error loading events: ' + err.message, true)
    });
  }

  resetForm(): void {
    this.editingId.set(null);
    this.form = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' };
  }

  private showMessage(msg: string, error: boolean): void {
    this.feedback.set(msg);
    this.isError.set(error);
  }
}
