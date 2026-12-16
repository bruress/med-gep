import { Component, inject, OnInit, signal } from "@angular/core";
import { HeaderComponent } from "../../layout/header/header";
import { FooterComponent } from "../../layout/footer/footer";
import { RouterOutlet } from "@angular/router";
import { DatePipe } from "@angular/common";
import { DocumentApi, DocumentRow } from "./document-api";

@Component({
  imports: [HeaderComponent, FooterComponent, RouterOutlet, DatePipe],
  selector: "app-document-page",
  templateUrl: "./document-page.html"
})

export class DocumentPageComponent implements OnInit {
  private readonly api = inject(DocumentApi);

  readonly documents = signal<DocumentRow[]>([]);
  readonly uploadError = signal('');
  readonly uploading = signal(false);

  ngOnInit() {
    this.loadDocuments();
  }

  loadDocuments() {
    this.api.list().subscribe({
      next: (documents) => this.documents.set(documents),
      error: (error) => console.error('Ошибка получения списка документов', error),
    });
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;

    this.uploading.set(true);
    this.uploadError.set('');
    this.api.upload(file).subscribe({
      next: () => {
        this.uploading.set(false);
        input.value = '';
        this.loadDocuments();
      },
      error: (response) => {
        this.uploading.set(false);
        input.value = '';
        this.uploadError.set(response.error?.message ?? 'Не удалось загрузить документ');
      },
    });
  }
}
