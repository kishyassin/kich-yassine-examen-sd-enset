import { Routes } from '@angular/router';
import { BeneficiariesComponent } from './components/beneficiaries/beneficiaries.component';
import { ChatComponent } from './components/chat/chat.component';
import { TransfersComponent } from './components/transfers/transfers.component';

export const routes: Routes = [
  { path: '', redirectTo: 'beneficiaries', pathMatch: 'full' },
  { path: 'beneficiaries', component: BeneficiariesComponent },
  { path: 'transfers', component: TransfersComponent },
  { path: 'chat', component: ChatComponent }
];
