package example.controller;

import example.dao.OperationLogRepository;
import example.response.ApiResponse;
import example.services.MinLevel;
import example.user.OperationLog;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class LogController {

    private final OperationLogRepository logRepository;

    @GetMapping("/logs")
    @MinLevel(8)   // 院长及以上可查看日志
    public ResponseEntity<ApiResponse<Page<OperationLog>>> getLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Specification<OperationLog> spec = Specification.where((Specification<OperationLog>) null);

        if (StringUtils.hasText(operator)) {
            spec = spec.and((root, query, cb) -> cb.like(root.get("operator"), "%" + operator + "%"));
        }
        if (startTime != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createTime"), startTime));
        }
        if (endTime != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("createTime"), endTime));
        }

        Page<OperationLog> logPage = logRepository.findAll(spec, pageable);
        return ResponseEntity.ok(ApiResponse.success(logPage));
    }
}
