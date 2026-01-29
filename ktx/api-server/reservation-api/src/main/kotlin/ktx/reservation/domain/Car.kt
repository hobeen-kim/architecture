package ktx.reservation.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "car")
class Car(
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "car_id")
  val id: Long = 0,

  @Column(name = "train_id", nullable = false)
  val trainId: Long,

  @Column(name = "car_number", nullable = false)
  val carNumber: Int,
)
