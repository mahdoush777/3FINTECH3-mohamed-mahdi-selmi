import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ProjetsDetaillesComponent } from './projets-detailles';

describe('ProjetsDetaillesComponent', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<ProjetsDetaillesComponent>;
  let page: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ProjetsDetaillesComponent);
    page = fixture.nativeElement;
    fixture.detectChanges();
    http.expectOne('/api/projet-detaille/all').flush([
      {
        id: 3, description: 'Pipeline', technologie: 'Jenkins', coutProvisoire: 100,
        dateDebut: '2026-12-25', projet: { id: 7, sujet: 'DevOps' },
      },
    ]);
    http.expectOne('/api/projet/all').flush([
      { id: 5, sujet: 'Site web' },
      { id: 7, sujet: 'DevOps' },
    ]);
    await fixture.whenStable();
  });

  function cliquer(texte: string) {
    const bouton = Array.from(page.querySelectorAll('button')).find((b) => b.textContent?.includes(texte));
    bouton!.click();
    fixture.detectChanges();
  }

  it('affiche le projet de chaque detail', () => {
    expect(page.querySelector('tbody')?.textContent).toContain('DevOps');
  });

  it('envoie le projet choisi pour un nouveau detail', () => {
    cliquer('Ajouter');
    const liste = page.querySelector('select')!;
    liste.value = '5';
    liste.dispatchEvent(new Event('change'));
    cliquer('Enregistrer');

    const envoi = http.expectOne({ method: 'POST', url: '/api/projet-detaille/add' });
    expect(envoi.request.body.projet).toEqual({ id: 5 });
  });

  it('montre et garde le projet quand on modifie un detail', () => {
    cliquer('Modifier');
    expect(page.querySelector('select')!.value).toBe('7');
    cliquer('Mettre à jour');

    const envoi = http.expectOne({ method: 'PUT', url: '/api/projet-detaille/update' });
    expect(envoi.request.body.projet).toEqual({ id: 7 });
  });
});
