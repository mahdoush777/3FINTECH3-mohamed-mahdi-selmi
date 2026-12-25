import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('affiche le menu avec les quatre pages', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;

    expect(page.querySelector('.brand-name')?.textContent).toContain('DevOps');
    const liens = Array.from(page.querySelectorAll('a.nav-item')).map((a) => a.getAttribute('href'));
    expect(liens).toEqual(['/entreprises', '/equipes', '/projets', '/projets-detailles']);
  });
});
