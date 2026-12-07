import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="navbar">
      <div class="brand">Bank Microservices</div>
      <nav class="nav-links">
        <a routerLink="/beneficiaries" routerLinkActive="active">Beneficiaries</a>
        <a routerLink="/transfers" routerLinkActive="active">Transfers</a>
        <a routerLink="/chat" routerLinkActive="active">AI Chatbot</a>
      </nav>
    </header>
    <main class="container">
      <router-outlet />
    </main>
  `
})
export class App {}
