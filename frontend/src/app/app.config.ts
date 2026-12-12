import { registerLocaleData } from '@angular/common';
import { provideHttpClient, withXsrfConfiguration } from '@angular/common/http';
import localeFrCa from '@angular/common/locales/fr-CA';
import {
  ApplicationConfig, LOCALE_ID, inject, provideAppInitializer, provideBrowserGlobalErrorListeners, provideZoneChangeDetection
} from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { routes } from './app.routes';
import { CarteLeaflet } from './carte/carte-leaflet';
import { CarteService } from './carte/carte.service';
import { SessionService } from './core/session.service';

registerLocaleData(localeFrCa);

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes, withComponentInputBinding()),
    // Jeton CSRF : cookie XSRF-TOKEN émis par Spring Security, renvoyé dans l'en-tête X-XSRF-TOKEN
    provideHttpClient(withXsrfConfiguration({ cookieName: 'XSRF-TOKEN', headerName: 'X-XSRF-TOKEN' })),
    { provide: LOCALE_ID, useValue: 'fr-CA' },
    // Bonus : port cartographique et son adaptateur Leaflet/OpenStreetMap
    { provide: CarteService, useClass: CarteLeaflet },
    provideAppInitializer(() => inject(SessionService).charger())
  ]
};
