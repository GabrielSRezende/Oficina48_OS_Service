package br.com.oficina48.interfaces.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestErrorController {

    private static final Logger log = LoggerFactory.getLogger(TestErrorController.class);

    @GetMapping("/error")
    public String forceError() {
        MDC.put("ordemId", "999");
        MDC.put("status", "TESTE");
        log.error("falha_processamento_ordem");
        MDC.clear();
        return "erro logado";
    }
}