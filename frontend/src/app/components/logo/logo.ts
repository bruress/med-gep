import { Component } from "@angular/core";

@Component({
    selector: "app-logo",
    template: `
        <div class="flex gap-[10px]">
            <img src="/logo_icon.svg" alt="Логотип МедГеп">
            <h1 class="text-3xl bg-clip-text font-bold text-transparent bg-[linear-gradient(to_right,#EE2F53_55%,#0D4CD3_44%)]">медгеп</h1>
        </div>
    `
})

export class LogoComponent{}
