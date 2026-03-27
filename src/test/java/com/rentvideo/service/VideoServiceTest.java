package com.rentvideo.service;

import com.rentvideo.dto.VideoDTO;
import com.rentvideo.dto.VideoRequest;
import com.rentvideo.entity.Video;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VideoServiceTest {
    @Mock
    private VideoRepository videoRepository;

    @InjectMocks
    private VideoService videoService;

    private Video video;
    private VideoRequest videoRequest;

    @BeforeEach
    void setUp() {
        video = Video.builder()
                .id(1L)
                .title("Test Movie")
                .director("Director Name")
                .genre("Action")
                .availableForRent(true)
                .build();

        videoRequest = new VideoRequest("Test Movie", "Director Name", "Action");
    }

    @Test
    void testGetAllAvailableVideos() {
        List<Video> videos = Arrays.asList(video);
        when(videoRepository.findByAvailableForRentTrue()).thenReturn(videos);

        List<VideoDTO> result = videoService.getAllAvailableVideos();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Movie", result.get(0).getTitle());
    }

    @Test
    void testGetVideoById() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));

        VideoDTO result = videoService.getVideoById(1L);

        assertNotNull(result);
        assertEquals("Test Movie", result.getTitle());
    }

    @Test
    void testGetVideoByIdNotFound() {
        when(videoRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> videoService.getVideoById(1L));
    }

    @Test
    void testCreateVideo() {
        when(videoRepository.save(any(Video.class))).thenReturn(video);

        VideoDTO result = videoService.createVideo(videoRequest);

        assertNotNull(result);
        assertEquals("Test Movie", result.getTitle());
        verify(videoRepository, times(1)).save(any(Video.class));
    }

    @Test
    void testUpdateVideo() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        when(videoRepository.save(any(Video.class))).thenReturn(video);

        VideoDTO result = videoService.updateVideo(1L, videoRequest);

        assertNotNull(result);
        assertEquals("Test Movie", result.getTitle());
        verify(videoRepository, times(1)).save(any(Video.class));
    }

    @Test
    void testUpdateVideoNotFound() {
        when(videoRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, 
                () -> videoService.updateVideo(1L, videoRequest));
    }

    @Test
    void testDeleteVideo() {
        when(videoRepository.existsById(1L)).thenReturn(true);

        videoService.deleteVideo(1L);

        verify(videoRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteVideoNotFound() {
        when(videoRepository.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> videoService.deleteVideo(1L));
    }
}
