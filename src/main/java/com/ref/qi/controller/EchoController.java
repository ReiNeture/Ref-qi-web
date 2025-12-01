package com.ref.qi.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ref.qi.common.AuthUtils;
import com.ref.qi.dto.ApiResponse;
import com.ref.qi.dto.EchoResponseDTO;

@RestController
@RequestMapping("/test")
public class EchoController {

    @PostMapping("/echo")
    public ApiResponse<EchoResponseDTO> echo() {
        var dto = new EchoResponseDTO(AuthUtils.dcId());
        return ApiResponse.ok("0000", dto);
    }
}