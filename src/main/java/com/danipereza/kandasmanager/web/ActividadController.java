package com.danipereza.kandasmanager.web;

import com.danipereza.kandasmanager.domain.Actividad;
import org.springframework.roo.addon.web.mvc.controller.scaffold.RooWebScaffold;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/actividades")
@Controller
@RooWebScaffold(path = "actividades", formBackingObject = Actividad.class)
public class ActividadController {
}
