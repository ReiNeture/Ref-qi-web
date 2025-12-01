package com.ref.qi.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ref.qi.dto.ApiResponse;
import com.ref.qi.dto.LeaderboardEntryDTO;
import com.ref.qi.service.LeaderboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    /**
     * 取得修為排行榜 Top 10
     */
	@GetMapping("/top10")
	public ApiResponse<List<LeaderboardEntryDTO>> getTop10Cultivation() {
		List<LeaderboardEntryDTO> dto = leaderboardService.getTop10ByCultivation();
		return ApiResponse.ok("/leaderboard/top10", dto);
	}
    
}