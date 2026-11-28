package by.pavelkht.service_program_on_spring.service;

import by.pavelkht.service_program_on_spring.database.entity.NodePart;
import by.pavelkht.service_program_on_spring.database.entity.Part;
import by.pavelkht.service_program_on_spring.database.repository.PartRepository;
import by.pavelkht.service_program_on_spring.dto.CreateUpdatePartDto;
import by.pavelkht.service_program_on_spring.dto.NodeDto;
import by.pavelkht.service_program_on_spring.dto.PartSearchDto;
import by.pavelkht.service_program_on_spring.mapper.PartMapper;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для обработки запчастей
 */

@Service
@RequiredArgsConstructor
@Transactional
public class PartService {
    private final PartRepository partRepository;
    private final PartMapper partMapper;

    public void create(CreateUpdatePartDto dto){
        // Создать новую запчасть
        partRepository
                .save(Part
                        .builder()
                        .name(dto.name())
                        .article(dto.article())
                        .price(dto.price())
                        .build()
                );
    }

    public void update(Long id, CreateUpdatePartDto dto){
        // Отредактировать запчасть
        partRepository.findById(id).ifPresent(part -> {
            part.setName(dto.name());
            part.setArticle(dto.article());
            part.setPrice(dto.price());
            partRepository.save(part);
        });
    }

    public void delete(Long id){
        // Удаление запчасти.
        if (partRepository.existsById(id)){
            try {
                partRepository.deleteById(id);
            } catch (Exception e) {
                throw new IllegalStateException("Данная запчасть используется! Сначала удалите ее из схем!");
            }
        }
    }



    public List<PartSearchDto> findByNameOrArticle(String query){
        // Данный метод ищет запчасть по имени или артикулу
        return partRepository.findAll(matchesQuery(query, false))
                .stream()
                .map(partMapper::mapFrom)
                .toList();
    }

    public Page<PartSearchDto> findParts(int page, int size, String query, boolean unusedOnly){
        // Метод возвращает список запчастй с пагинацией в админку
        // ДОРАБОТАЙ ВЫБОРКУ НЕ ИСПОЛЬЗУЕМЫХ В ДЕТАЛИРОВКАХ ЗАПЧАСТЕЙ
        return partRepository.findAll(matchesQuery(query, unusedOnly), PageRequest.of(page, size))
                .map(partMapper::mapFrom);
    }

    private static Specification<Part> matchesQuery(String query, Boolean unusedOnly) {
        // Вспомогательный метод для формирования Specification объекта и построения запроса.
        // Используется при поиске по названию или артикулу.
        return (root, q, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Если запрос пустой и сироты НЕ выбраны
            if (query == null || query.isBlank() && !unusedOnly) return null;

            // Собрать тех, у кого артикул или имя имеет вхождение (работает с используемыми и сиротами):
            String like = "%" + query.toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("name")), like),
                    cb.like(cb.lower(root.get("article")), like)
            ));

            // Если нужно искать только в неиспользуемых:
            if (unusedOnly) {
                Subquery<Integer> sub = q.subquery(Integer.class);
                Root<NodePart> np = sub.from(NodePart.class);
                sub.select(cb.literal(1))
                        .where(cb.equal(np.get("part").get("id"), root.get("id")));
                predicates.add(cb.not(cb.exists(sub)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }





}
