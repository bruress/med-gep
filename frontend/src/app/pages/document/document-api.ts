import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface DocumentRow {
  id: number;
  name: string | null;
  patientName: string | null;
  processedAt: string;
  cctCode: number | null;
  diagnosisCode: string | null;
  confirmed: boolean | null;
}

// создаем сервис + делать доступным везде
@Injectable({ providedIn: 'root' })
export class DocumentApi {
  private readonly http = inject(HttpClient);

  // загрузка документов
  list() {
    return this.http.get<DocumentRow[]>('/api/documents');
  }

  // загрузка файла
  upload(file: File) {
    const form = new FormData();
    form.append('file', file);
    return this.http.post<{ message: string }>('/api/documents', form);
  }
}
