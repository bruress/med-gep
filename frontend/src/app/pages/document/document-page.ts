import { Component } from "@angular/core";
import { HeaderComponent } from "../../layout/header/header";
import { FooterComponent } from "../../layout/footer/footer";
import { RouterOutlet } from "@angular/router";

@Component({
  imports: [HeaderComponent, FooterComponent, RouterOutlet],
  selector: "app-document-page",
  templateUrl: "./document-page.html"
})

export class DocumentPageComponent{}
