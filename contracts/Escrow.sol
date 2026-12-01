// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

import "./erc20.sol";

/**
 * @title Escrow (Sovereign Notarial Escrow according to § 36 BeurkG)
 * Holds funds securely in escrow until notarial verification or mutual release.
 */
contract Escrow {
    enum EscrowStatus { PENDING, FUNDED, COMPLETED, REFUNDED }

    struct EscrowItem {
        uint256 id;
        address payable depositor;
        address payable beneficiary;
        uint256 amount;
        address tokenAddress; // address(0) for native currency, else ERC-20
        bytes32 notarialSealHash;
        EscrowStatus status;
        uint256 createdAt;
    }

    address public immutable sovereignAdmin;
    uint256 public nextEscrowId;
    mapping(uint256 => EscrowItem) public escrows;

    event EscrowCreated(uint256 indexed id, address indexed depositor, address indexed beneficiary, uint256 amount);
    event EscrowFunded(uint256 indexed id);
    event EscrowReleased(uint256 indexed id, bytes32 sealHash);
    event EscrowRefunded(uint256 indexed id);

    modifier onlyAdmin() {
        require(msg.sender == sovereignAdmin, "Only Sovereign Admin authorized");
        _;
    }

    constructor(address _admin) {
        require(_admin != address(0), "Invalid admin address");
        sovereignAdmin = _admin;
        nextEscrowId = 1;
    }

    function createEscrow(
        address payable _beneficiary,
        address _tokenAddress,
        bytes32 _notarialSealHash
    ) external payable returns (uint256) {
        require(_beneficiary != address(0), "Invalid beneficiary");
        uint256 id = nextEscrowId++;

        uint256 amount = msg.value;
        if (_tokenAddress != address(0)) {
            require(msg.value == 0, "Native ETH sent for ERC20 escrow");
            // Caller will fund via fundErc20Escrow
            amount = 0;
        }

        escrows[id] = EscrowItem({
            id: id,
            depositor: payable(msg.sender),
            beneficiary: _beneficiary,
            amount: amount,
            tokenAddress: _tokenAddress,
            notarialSealHash: _notarialSealHash,
            status: amount > 0 ? EscrowStatus.FUNDED : EscrowStatus.PENDING,
            createdAt: block.timestamp
        });

        emit EscrowCreated(id, msg.sender, _beneficiary, amount);
        return id;
    }

    function releaseEscrow(uint256 _id, bytes32 _verificationSeal) external {
        EscrowItem storage item = escrows[_id];
        require(item.status == EscrowStatus.FUNDED, "Escrow not in funded state");
        require(
            msg.sender == sovereignAdmin ||
            msg.sender == item.depositor ||
            _verificationSeal == item.notarialSealHash,
            "Unauthorized to release escrow"
        );

        item.status = EscrowStatus.COMPLETED;

        if (item.tokenAddress == address(0)) {
            item.beneficiary.transfer(item.amount);
        } else {
            IERC20(item.tokenAddress).transfer(item.beneficiary, item.amount);
        }

        emit EscrowReleased(_id, _verificationSeal);
    }

    function refundEscrow(uint256 _id) external onlyAdmin {
        EscrowItem storage item = escrows[_id];
        require(item.status == EscrowStatus.FUNDED, "Cannot refund unfunded escrow");

        item.status = EscrowStatus.REFUNDED;

        if (item.tokenAddress == address(0)) {
            item.depositor.transfer(item.amount);
        } else {
            IERC20(item.tokenAddress).transfer(item.depositor, item.amount);
        }

        emit EscrowRefunded(_id);
    }
}
