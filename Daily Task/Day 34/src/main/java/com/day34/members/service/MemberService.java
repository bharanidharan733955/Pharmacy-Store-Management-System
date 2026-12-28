package com.day34.members.service;

import com.day34.members.dto.MemberRequest;
import com.day34.members.dto.MemberResponse;
import com.day34.members.entity.MemberEntity;
import com.day34.members.exception.DuplicateEmailException;
import com.day34.members.exception.MemberNotFoundException;
import com.day34.members.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    // Constructor DI (replaces raw @Autowired field injection)
    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> getAllMembers() {
        return memberRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public MemberResponse createMember(MemberRequest req) {
        String email = req.email().trim();
        if (memberRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(email);
        }
        MemberEntity entity = new MemberEntity(
                req.name().trim(),
                email,
                req.membershipType().trim(),
                req.age(),
                req.active() == null || req.active()
        );
        return toResponse(memberRepository.save(entity));
    }

    @Transactional
    public MemberResponse updateMember(Long id, MemberRequest req) {
        MemberEntity entity = findOrThrow(id);
        String email = req.email().trim();
        if (memberRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateEmailException(email);
        }
        entity.setName(req.name().trim());
        entity.setEmail(email);
        entity.setMembershipType(req.membershipType().trim());
        entity.setAge(req.age());
        if (req.active() != null) {
            entity.setActive(req.active());
        }
        return toResponse(memberRepository.save(entity));
    }

    @Transactional
    public void deleteMember(Long id) {
        MemberEntity entity = findOrThrow(id);
        memberRepository.delete(entity);
    }

    private MemberEntity findOrThrow(Long id) {
        return memberRepository.findById(id).orElseThrow(() -> new MemberNotFoundException(id));
    }

    private MemberResponse toResponse(MemberEntity e) {
        return new MemberResponse(e.getId(), e.getName(), e.getEmail(), e.getMembershipType(), e.getAge(), e.isActive());
    }
}
