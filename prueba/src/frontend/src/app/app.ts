import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ConnectionStatus } from './status/connection-status';
import { DemoDateBanner } from './status/demo-date-banner';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ConnectionStatus, DemoDateBanner],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {}
