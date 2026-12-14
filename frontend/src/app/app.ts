import { Component, signal } from '@angular/core';
import { DocumentPageComponent } from './pages/document/document-page';

@Component({
  imports: [DocumentPageComponent],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('med-gep');
}
