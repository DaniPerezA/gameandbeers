package com.danipereza.kandasmanager.web;

import com.danipereza.kandasmanager.domain.Deporte;
import org.springframework.roo.addon.web.mvc.controller.scaffold.RooWebScaffold;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/deportes")
@Controller
@RooWebScaffold(path = "deportes", formBackingObject = Deporte.class)
public class DeporteController {
}
