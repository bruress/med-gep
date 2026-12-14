import { Component } from "@angular/core";

@Component({
  selector: "app-logo",
  template: `
        <a href="/" class="flex items-center gap-2.5 transition duration-300 hover:brightness-110">
            <img src="/logo_icon.svg" alt="">
            <span class="text-3xl bg-clip-text font-bold text-transparent bg-[linear-gradient(to_right,#EE2F53_55%,#0D4CD3_44%)]">медгеп</span>
        </a>
    `
})

export class LogoComponent{}
