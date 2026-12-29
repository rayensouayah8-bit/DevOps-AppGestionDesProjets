import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Projet } from '../models/projet.model';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ProjetService {
  private http = inject(HttpClient);
  private api = `${environment.apiUrl}/projet`;

  getAll()              { return this.http.get<Projet[]>(`${this.api}/all`); }
  getById(id: number)   { return this.http.get<Projet>(`${this.api}/get/${id}`); }
  add(p: Projet)        { return this.http.post<Projet>(`${this.api}/add`, p); }
  update(p: Projet)     { return this.http.put<Projet>(`${this.api}/update`, p); }
  delete(id: number)    { return this.http.delete<void>(`${this.api}/delete/${id}`); }
}
