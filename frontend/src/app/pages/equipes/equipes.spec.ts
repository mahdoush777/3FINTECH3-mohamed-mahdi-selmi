import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { EquipesComponent } from './equipes';

describe('EquipesComponent', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<EquipesComponent>;
  let page: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(EquipesComponent);
    page = fixture.nativeElement;
    fixture.detectChanges();
    http.expectOne('/api/equipe/all').flush([
      { id: 1, nom: 'Equipe A', specialite: 'CI', entreprise: { id: 2, nom: 'Esprit' } },
    ]);
    http.expectOne('/api/entreprise/all').flush([
      { id: 2, nom: 'Esprit', adresse: 'Tunis' },
      { id: 4, nom: 'Autre', adresse: 'Sfax' },
    ]);
    await fixture.whenStable();
  });

  function cliquer(texte: string) {
    const bouton = Array.from(page.querySelectorAll('button')).find((b) => b.textContent?.includes(texte));
    bouton!.click();
    fixture.detectChanges();
  }

  it("montre et garde l'entreprise quand on modifie une equipe", () => {
    cliquer('Modifier');
    expect(page.querySelector('select')!.value).toBe('2');
    cliquer('Mettre à jour');

    const envoi = http.expectOne({ method: 'PUT', url: '/api/equipe/update' });
    expect(envoi.request.body.entreprise).toEqual({ id: 2 });
  });
});
