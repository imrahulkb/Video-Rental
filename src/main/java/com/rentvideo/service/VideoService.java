package com.rentvideo.service;

import com.rentvideo.dto.VideoDTO;
import com.rentvideo.dto.VideoRequest;
import com.rentvideo.entity.Video;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VideoService {
    @Autowired
    private VideoRepository videoRepository;

    public List<VideoDTO> getAllAvailableVideos() {
        return videoRepository.findByAvailableForRentTrue()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public VideoDTO getVideoById(Long videoId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));
        return mapToDTO(video);
    }

    public VideoDTO createVideo(VideoRequest request) {
        Video video = Video.builder()
                .title(request.getTitle())
                .director(request.getDirector())
                .genre(request.getGenre())
                .availableForRent(true)
                .build();

        Video savedVideo = videoRepository.save(video);
        return mapToDTO(savedVideo);
    }

    public VideoDTO updateVideo(Long videoId, VideoRequest request) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));

        video.setTitle(request.getTitle());
        video.setDirector(request.getDirector());
        video.setGenre(request.getGenre());

        Video updatedVideo = videoRepository.save(video);
        return mapToDTO(updatedVideo);
    }

    public void deleteVideo(Long videoId) {
        if (!videoRepository.existsById(videoId)) {
            throw new ResourceNotFoundException("Video not found with id: " + videoId);
        }
        videoRepository.deleteById(videoId);
    }

    public Video getVideoByIdEntity(Long videoId) {
        return videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));
    }

    private VideoDTO mapToDTO(Video video) {
        return new VideoDTO(
                video.getId(),
                video.getTitle(),
                video.getDirector(),
                video.getGenre(),
                video.getAvailableForRent(),
                video.getCreatedAt(),
                video.getUpdatedAt()
        );
    }
}
