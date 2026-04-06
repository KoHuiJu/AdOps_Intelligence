package com.adops.controller;

import com.adops.entity.Channel;
import com.adops.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/channels")
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelService channelService;

    @GetMapping
    public List<Channel> list() {
        return channelService.findAll();
    }

    @PostMapping
    public Channel create(@RequestBody Channel channel) {
        return channelService.create(channel);
    }
}
