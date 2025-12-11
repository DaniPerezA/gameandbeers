package com.danipereza.kandasmanager.web;

import com.danipereza.kandasmanager.domain.Tipopartido;
import org.springframework.roo.addon.web.mvc.controller.scaffold.RooWebScaffold;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/tipopartidos")
@Controller
@RooWebScaffold(path = "tipopartidos", formBackingObject = Tipopartido.class)
public class TipopartidoController {
}
