import { Routes } from '@angular/router';
import {ChartComponent} from './history/chart/chart';

export const routes: Routes = [
  { path: 'history', component: ChartComponent },
  { path: '', redirectTo: 'history', pathMatch: 'full' }
];
