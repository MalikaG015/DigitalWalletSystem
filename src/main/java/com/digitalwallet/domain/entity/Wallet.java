package com.digitalwallet.domain.entity;

import com.digitalwallet.domain.enums.WalletStatus;
import com.digitalwallet.domain.valueobject.Money;
import com.digitalwallet.exception.InsufficientBalanceException;
import com.digitalwallet.exception.InvalidWalletStateException;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "wallets",
        indexes = {
                @Index(name = "idx_wallets_user_id", columnList = "user_id")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Wallet extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "balance_amount", nullable = false, precision = 19, scale = 4)),
            @AttributeOverride(name = "currency", column = @Column(name = "balance_currency", nullable = false, length = 3))
    })
    private Money balance;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private WalletStatus status = WalletStatus.ACTIVE;

    public void credit(Money amount) {
        assertActive();
        this.balance = this.balance.add(amount);
    }

    public void debit(Money amount) {
        assertActive();
        if (!this.balance.isGreaterThanOrEqual(amount)) {
            throw new InsufficientBalanceException(getId(), this.balance, amount);
        }
        this.balance = this.balance.subtract(amount);
    }

    public void assertActive() {
        if (this.status != WalletStatus.ACTIVE) {
            throw new InvalidWalletStateException(getId(), this.status);
        }
    }

    public void assertSameCurrency(Money amount) {
        if (!this.balance.getCurrency().equals(amount.getCurrency())) {
            throw new IllegalArgumentException(
                    "wallet currency " + this.balance.getCurrency()
                            + " does not match transaction currency " + amount.getCurrency()
            );
        }
    }
}
