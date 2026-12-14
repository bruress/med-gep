import { Component } from "@angular/core";
import { LogoComponent } from "../../components/logo/logo";


@Component({
  imports: [LogoComponent],
  selector: "app-footer",
  template: `
    <footer class="bg-[#EFF5F9] h-40 items-center flex">
      <div class="page-container flex justify-between">
          <app-logo />
          <a href="/" class="text-2xl hover:text-[#0D4CD3] text-[#74808C] font-bold duration-300 button-click">документы</a>
      </div>
    </footer>
  `
})

export class FooterComponent{}
