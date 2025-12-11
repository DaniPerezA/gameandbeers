package com.danipereza.kandasmanager.web;

import com.danipereza.kandasmanager.domain.Color;
import org.springframework.roo.addon.web.mvc.controller.scaffold.RooWebScaffold;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/colores")
@Controller
@RooWebScaffold(path = "colores", formBackingObject = Color.class)
public class ColorController {
}
