import { Component } from "@angular/core";
import { LogoComponent } from "../../components/logo/logo";

@Component({
  imports: [LogoComponent],
  selector: "app-header",
  template: `
    <header class="page-container py-[26px]">
      <div class="flex justify-between">
          <app-logo />
          <a href="/" class="text-2xl text-[#0D4CD3] font-bold duration-300 button-click hover:text-[#1046B8]">документы</a>
      </div>
    </header>
  `

})
export class HeaderComponent{}
