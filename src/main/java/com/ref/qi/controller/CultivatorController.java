package com.ref.qi.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ref.qi.dto.ApiResponse;
import com.ref.qi.dto.BreakthroughPreviewDTO;
import com.ref.qi.dto.BreakthroughResponse;
import com.ref.qi.dto.CultivatorDTO;
import com.ref.qi.dto.TrainRequest;
import com.ref.qi.dto.TrainResponse;
import com.ref.qi.service.BreakthroughPreviewService;
import com.ref.qi.service.BreakthroughService;
import com.ref.qi.service.IdentifyService;
import com.ref.qi.service.QiDataService;
import com.ref.qi.service.TrainService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/cultivator")
public class CultivatorController {

    private final QiDataService qiDataService;
    private final IdentifyService identifyService;
    private final TrainService trainService;
    private final BreakthroughPreviewService breakthroughPreviewService;
    private final BreakthroughService breakthroughService;

    /**
     * 鑑定靈根
     */
    @PostMapping("/identify")
    public ApiResponse<CultivatorDTO> doIdentify() {
        CultivatorDTO cultivatorDTO = identifyService.identify();
        return ApiResponse.ok("/identify", cultivatorDTO);
    }
    
    /**
     * 修仙資料查詢
     */
    @GetMapping("/qi")
    public ApiResponse<CultivatorDTO> getCultivator() {
        CultivatorDTO cultivatorDTO = qiDataService.getCultivatorData();
        return ApiResponse.ok("/qi", cultivatorDTO);
    }
    
    /**
     * 移除修仙資料
     */
    @DeleteMapping("/reset")
    public ApiResponse<String> deleteCultivator() {
    	int count = qiDataService.deleteByDcId();
        return ApiResponse.ok("/reset", String.valueOf(count));
    }
    
    /**
     * 修練
     */
    @PostMapping("/train")
    public ApiResponse<TrainResponse> doTrain(@RequestBody TrainRequest req) {
        String place = req.place();
        TrainResponse TrainResponse = trainService.train(place);
        return ApiResponse.ok("/train", TrainResponse);
    }
    
    /**
     * 突破查詢
     */
    @GetMapping("/breakthrough-preview")
    public ApiResponse<BreakthroughPreviewDTO> doBreakthroughPreview() {
        BreakthroughPreviewDTO dto = breakthroughPreviewService.preview();
        return ApiResponse.ok("/cultivator/breakthrough-preview", dto);
    }
    
    /**
     * 執行突破
     */
    @PostMapping("/breaks")
    public ApiResponse<BreakthroughResponse> doBreaks() {
        BreakthroughResponse dto = breakthroughService.breakthrough();
        return ApiResponse.ok("/cultivator/breaks", dto);
    }
    
}
