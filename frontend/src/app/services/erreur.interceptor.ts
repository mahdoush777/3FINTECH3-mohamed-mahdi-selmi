import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { ErreurService } from './erreur.service';

/** Passe sur chaque appel à l'API : si elle refuse, son message s'affiche au lieu d'un silence. */
export const erreurInterceptor: HttpInterceptorFn = (requete, suivant) => {
  const erreur = inject(ErreurService);
  erreur.message.set('');

  return suivant(requete).pipe(
    catchError((reponse: HttpErrorResponse) => {
      erreur.message.set(reponse.error?.detail ?? 'Le serveur ne répond pas correctement. Réessayez dans un instant.');
      return throwError(() => reponse);
    })
  );
};
