
package com.suman.backend.entity;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "request_rate_limit")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestRateLimitRecord {

  @Id
  @Column(name = "session_id")
  private String sessionId;

  @Column(name = "url_path")
  private String urlPath;

  @Column(name = "url_type")
  private String urlType;

  @Column(name = "hit_count")
  private Long hitCount;

  @Column(name = "ttl")
  private Long ttl;
}
