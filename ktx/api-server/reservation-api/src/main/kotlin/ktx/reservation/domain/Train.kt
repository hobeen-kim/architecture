package ktx.reservation.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "train")
class Train(
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "train_id")
  val id: Long = 0,

  @Column(name = "name", nullable = false)
  val name: String,
)
