package com.product.dttProcuct.controller;

import com.product.dttProcuct.dto.CommentDto;
import com.product.dttProcuct.dto.ResponseDto;
import com.product.dttProcuct.exception.CommentNotFoundException;
import com.product.dttProcuct.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<ResponseDto> createComment(@RequestBody @Valid CommentDto commentDto) throws CommentNotFoundException {
        return new ResponseEntity<>(commentService.createComment(commentDto).get(), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CommentDto>> getAllComments() throws CommentNotFoundException {
        return new ResponseEntity<>(commentService.getAllComments(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommentDto> getCommentById(@PathVariable Long id) throws CommentNotFoundException {
        return new ResponseEntity<>(commentService.getCommentById(id).get(), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseDto> updateComment(@RequestBody @Valid CommentDto commentDto, @PathVariable Long id) throws CommentNotFoundException {
        return new ResponseEntity<>(commentService.updateComment(id, commentDto).get(), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseDto> deleteComment(@PathVariable Long id) throws CommentNotFoundException {
        commentService.deleteComment(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
