# CAR-HMS : interface Angular

Application monopage Angular 20 (TypeScript) qui appelle l'API web REST du backend Spring Boot (`/api/...`).

```bash
npm install
npm start          # http://localhost:4200, requêtes /api relayées vers http://localhost:8080 (proxy.conf.json)
npm run build      # version de production dans dist/frontend
```

- `src/app/core` : client de l'API, session de l'utilisateur, gardes de navigation, libellés.
- `src/app/pages` : une vue par cas d'utilisation (parcourir, détail et inscription, connexion, adhésion,
  mes inscriptions, profil, créer une randonnée, gestion, administration).
