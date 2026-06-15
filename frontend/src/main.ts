// sockjs-client (used by the realtime STOMP transport) expects a Node-style `global`.
// Map it to `window` in the browser so it loads correctly.
(window as any).global = window;

import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { AppComponent } from './app/app.component';

bootstrapApplication(AppComponent, appConfig)
  .catch((err) => console.error(err));
