package com.product.dttProcuct.service;


import com.product.dttProcuct.dto.CommentDto;
import com.product.dttProcuct.dto.ResponseDto;
import com.product.dttProcuct.exception.CommentNotFoundException;
import com.product.dttProcuct.mapper.CommentMapper;
import com.product.dttProcuct.model.Comment;
import com.product.dttProcuct.model.Person;
import com.product.dttProcuct.repository.CommentRepository;
import com.product.dttProcuct.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PersonRepository personRepository;
    private final CommentMapper commentMapper;
    public Optional<ResponseDto> createComment(CommentDto commentDto) throws CommentNotFoundException {
        Person author = personRepository.findById(commentDto.getAuthorId())
                .orElseThrow(() -> new CommentNotFoundException("Author not found"));

        Comment comment = new Comment();
        comment.setContent(commentDto.getContent());
        comment.setCreationDate(commentDto.getCreationDate());
        comment.setAuthor(author);

        Comment savedComment = commentRepository.save(comment);

        return Optional.of(new ResponseDto("Comment created successfully with ID " + savedComment.getId()));
    }

    public List<CommentDto> getAllComments() throws CommentNotFoundException {
        List<Comment> comments = commentRepository.findAll();
        if (comments.isEmpty()) {
            throw new CommentNotFoundException("No comments found");
        }
        return comments.stream().map(commentMapper::toDto).collect(Collectors.toList());
    }

    public Optional<CommentDto> getCommentById(Long id) throws CommentNotFoundException {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException("Comment not found with ID " + id));
        return Optional.of(commentMapper.toDto(comment));
    }

    public Optional<ResponseDto> updateComment(Long id, CommentDto commentDto) throws CommentNotFoundException {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException("Comment not found with ID " + id));

        Person author = personRepository.findById(commentDto.getAuthorId())
                .orElseThrow(() -> new CommentNotFoundException("Author not found"));

        comment.setContent(commentDto.getContent());
        comment.setCreationDate(commentDto.getCreationDate());
        comment.setAuthor(author);

        commentRepository.save(comment);

        return Optional.of(new ResponseDto("Comment updated successfully"));
    }

    public void deleteComment(Long id) throws CommentNotFoundException {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException("Comment not found with ID " + id));
        commentRepository.delete(comment);
    }

}