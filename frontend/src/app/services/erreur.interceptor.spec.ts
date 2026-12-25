import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from '../app';
import { EntrepriseService } from './entreprise.service';
import { erreurInterceptor } from './erreur.interceptor';

describe('Messages d\'erreur', () => {
  let http: HttpTestingController;
  let page: HTMLElement;
  let afficher: () => void;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([]), provideHttpClient(withInterceptors([erreurInterceptor])), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(App);
    page = fixture.nativeElement;
    afficher = () => fixture.detectChanges();
    afficher();
  });

  const alerte = () => page.querySelector('[role="alert"]');

  it("montre le message de l'API quand une suppression est refusée, puis l'efface", () => {
    TestBed.inject(EntrepriseService).delete(1).subscribe({ error: () => {} });
    http.expectOne({ method: 'DELETE', url: '/api/entreprise/delete/1' })
      .flush({ detail: 'Action refusée : cet élément est encore utilisé.' }, { status: 409, statusText: 'Conflict' });
    afficher();
    expect(alerte()?.textContent).toContain('encore utilisé');

    alerte()!.querySelector('button')!.click();
    afficher();
    expect(alerte()).toBeNull();
  });

  it('montre un message simple quand Spring ne répond pas, et le retire au prochain appel', () => {
    TestBed.inject(HttpClient).get('/api/entreprise/all').subscribe({ error: () => {} });
    http.expectOne('/api/entreprise/all').flush('<html>502</html>', { status: 502, statusText: 'Bad Gateway' });
    afficher();
    expect(alerte()?.textContent).toContain('Le serveur ne répond pas');

    TestBed.inject(HttpClient).get('/api/entreprise/all').subscribe();
    http.expectOne('/api/entreprise/all').flush([]);
    afficher();
    expect(alerte()).toBeNull();
  });
});
