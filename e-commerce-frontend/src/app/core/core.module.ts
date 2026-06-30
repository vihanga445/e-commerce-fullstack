import { NgModule } from '@angular/core';
import { FooterComponent } from './components/footer/footer.component';
import { NavbarComponent } from './components/navbar/navbar.component';
import { ProductCardComponent } from './components/product-card/product-card.component';
import { CommonModule } from '@angular/common';

@NgModule({
  declarations: [FooterComponent, NavbarComponent, ProductCardComponent],
  imports: [CommonModule],
  exports: [FooterComponent, NavbarComponent, ProductCardComponent],
})
export class SharedModule {}
