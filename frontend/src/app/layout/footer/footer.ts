import { Component } from "@angular/core";
import { LogoComponent } from "../../components/logo/logo";


@Component({
  imports: [LogoComponent],
  selector: "app-footer",
  template: `
    <footer class="bg-[#EFF5F9] h-40 items-center flex">
      <div class="page-container flex justify-between">
          <app-logo />
          <h2 class="text-2xl hover:text-[#0D4CD3] text-[#74808C] font-bold">документы</h2>
      </div>
    </footer>
  `
})

export class FooterComponent{}
