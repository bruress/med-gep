import { Component } from "@angular/core";

@Component({
  selector: "app-header",
  template: `
    <header class="page-container py-[26px]">
      <div class="flex justify-between">
        <div class="flex gap-[10px] items-center">
          <img src="/logo_icon.svg" alt="Логотип МедГеп">
          <h1 class="text-3xl bg-clip-text font-bold text-transparent bg-[linear-gradient(to_right,#EE2F53_55%,#0D4CD3_44%)]">медгеп</h1>
        </div>
          <nav class="text-2xl text-[#0D4CD3] font-bold">документы</nav>
      </div>
    </header>
  `

})
export class HeaderComponent{}
