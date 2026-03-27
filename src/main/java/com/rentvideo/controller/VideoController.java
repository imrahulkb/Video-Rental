package com.rentvideo.controller;

import com.rentvideo.dto.VideoDTO;
import com.rentvideo.dto.VideoRequest;
import com.rentvideo.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class VideoController {
    @Autowired
    private VideoService videoService;

    @GetMapping("/videos")
    public ResponseEntity<List<VideoDTO>> getAllAvailableVideos() {
        List<VideoDTO> videos = videoService.getAllAvailableVideos();
        return new ResponseEntity<>(videos, HttpStatus.OK);
    }

    @GetMapping("/videos/{videoId}")
    public ResponseEntity<VideoDTO> getVideoById(@PathVariable Long videoId) {
        VideoDTO video = videoService.getVideoById(videoId);
        return new ResponseEntity<>(video, HttpStatus.OK);
    }

    @PostMapping("/admin/videos/create")
    public ResponseEntity<VideoDTO> createVideo(@RequestBody VideoRequest request) {
        VideoDTO video = videoService.createVideo(request);
        return new ResponseEntity<>(video, HttpStatus.CREATED);
    }

    @PutMapping("/admin/videos/{videoId}/update")
    public ResponseEntity<VideoDTO> updateVideo(@PathVariable Long videoId, @RequestBody VideoRequest request) {
        VideoDTO video = videoService.updateVideo(videoId, request);
        return new ResponseEntity<>(video, HttpStatus.OK);
    }

    @DeleteMapping("/admin/videos/{videoId}/delete")
    public ResponseEntity<String> deleteVideo(@PathVariable Long videoId) {
        videoService.deleteVideo(videoId);
        return new ResponseEntity<>("Video deleted successfully", HttpStatus.OK);
    }
}
