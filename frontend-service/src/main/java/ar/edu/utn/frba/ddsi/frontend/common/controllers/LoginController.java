package ar.edu.utn.frba.ddsi.frontend.common.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class LoginController {

  @GetMapping("/login")
  public String login() {
    return "login";
  }
}
