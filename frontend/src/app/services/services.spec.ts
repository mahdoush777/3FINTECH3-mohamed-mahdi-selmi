import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { EntrepriseService } from './entreprise.service';
import { EquipeService } from './equipe.service';
import { ProjetDetailleService } from './projet-detaille.service';
import { ProjetService } from './projet.service';

describe('Services', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it("passent tous par /api, sans adresse de serveur ecrite dans le code", () => {
    TestBed.inject(EntrepriseService).getAll().subscribe();
    TestBed.inject(EquipeService).getAll().subscribe();
    TestBed.inject(ProjetService).getAll().subscribe();
    TestBed.inject(ProjetDetailleService).getAll().subscribe();

    for (const nom of ['entreprise', 'equipe', 'projet', 'projet-detaille']) {
      http.expectOne({ method: 'GET', url: `/api/${nom}/all` }).flush([]);
    }
  });
});
