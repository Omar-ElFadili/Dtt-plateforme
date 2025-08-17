package com.product.dttProcuct.mapper;

import com.product.dttProcuct.dto.CommentDto;
import com.product.dttProcuct.model.Comment;
import com.product.dttProcuct.model.Person;
import com.product.dttProcuct.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommentMapper {

    private final PersonRepository personRepository;

    // De entity vers DTO
    public CommentDto toDto(Comment comment) {
        if (comment == null) {
            return null;
        }
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setCreationDate(comment.getCreationDate());
        if (comment.getAuthor() != null) {
            dto.setAuthorId(comment.getAuthor().getId());
        }
        return dto;
    }

    // De DTO vers entity
    public Comment toEntity(CommentDto dto) {
        if (dto == null) {
            return null;
        }
        Comment comment = new Comment();
        comment.setId(dto.getId());
        comment.setContent(dto.getContent());
        comment.setCreationDate(dto.getCreationDate());

        if (dto.getAuthorId() != null) {
            Person author = personRepository.findById(dto.getAuthorId())
                    .orElseThrow(() -> new IllegalArgumentException("Author not found with id: " + dto.getAuthorId()));
            comment.setAuthor(author);
        } else {
            comment.setAuthor(null);
        }
        return comment;
    }
}
