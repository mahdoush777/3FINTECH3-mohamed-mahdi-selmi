import { Injectable, signal } from '@angular/core';

/** Le dernier message d'erreur à montrer à l'utilisateur. Vide : rien à montrer. */
@Injectable({ providedIn: 'root' })
export class ErreurService {
  message = signal('');
}
