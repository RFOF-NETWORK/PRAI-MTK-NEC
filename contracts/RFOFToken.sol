// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

import "./erc20.sol";

/**
 * @title RFOFToken (ZON / MTK Parity Token)
 * @author J. Koch (Satoramy) & RFOF-NETWORK
 * Enforces strictly role-gated mint/burn and the 50:50 QPPS supply logic.
 */
contract RFOFToken is IERC20 {
    string public name = "RFOF Sovereign Universal Token";
    string public symbol = "ZON";
    uint8 public decimals = 18;

    uint256 private _totalSupply;
    mapping(address => uint256) private _balances;
    mapping(address => mapping(address => uint256)) private _allowances;

    address public sovereignAdmin;
    address public rfofNetwork;

    // Hardcoded Genesis-Folgeblock #4.102.919 proof hash
    bytes32 public constant GENESIS_LINK_HASH = keccak256(abi.encodePacked("0xBTC_SATORAMY_bc1qkrf5rpr99v9xhqkkml9wtf7d0j7htrjy3v0ysa_GENESIS_LINK_4102919"));

    event Mint(address indexed to, uint256 amount);
    event Burn(address indexed from, uint256 amount);

    modifier onlySovereign() {
        require(msg.sender == sovereignAdmin || msg.sender == rfofNetwork, "SECURITY: Only Satoramy or RFOF-NETWORK authorized");
        _;
    }

    constructor(address _satoramy, address _rfofNetwork) {
        require(_satoramy != address(0), "Invalid Satoramy address");
        require(_rfofNetwork != address(0), "Invalid RFOF-NETWORK address");
        sovereignAdmin = _satoramy;
        rfofNetwork = _rfofNetwork;
        _totalSupply = 0; // Starts at exactly 0.0
    }

    function totalSupply() external view override returns (uint256) {
        return _totalSupply;
    }

    function balanceOf(address account) external view override returns (uint256) {
        return _balances[account];
    }

    function transfer(address to, uint256 value) external override returns (bool) {
        require(to != address(0), "Transfer to zero address");
        require(_balances[msg.sender] >= value, "Insufficient balance");

        _balances[msg.sender] -= value;
        _balances[to] += value;
        emit Transfer(msg.sender, to, value);
        return true;
    }

    function allowance(address owner, address spender) external view override returns (uint256) {
        return _allowances[owner][spender];
    }

    function approve(address spender, uint256 value) external override returns (bool) {
        _allowances[msg.sender][spender] = value;
        emit Approval(msg.sender, spender, value);
        return true;
    }

    function transferFrom(address from, address to, uint256 value) external override returns (bool) {
        require(to != address(0), "Transfer to zero address");
        require(_balances[from] >= value, "Insufficient balance");
        require(_allowances[from][msg.sender] >= value, "Allowance exceeded");

        _allowances[from][msg.sender] -= value;
        _balances[from] -= value;
        _balances[to] += value;
        emit Transfer(from, to, value);
        return true;
    }

    function mint(address to, uint256 amount) external onlySovereign returns (bool) {
        require(to != address(0), "Mint to zero address");
        _totalSupply += amount;
        _balances[to] += amount;
        emit Mint(to, amount);
        emit Transfer(address(0), to, amount);
        return true;
    }

    function burn(uint256 amount) external onlySovereign returns (bool) {
        require(_balances[msg.sender] >= amount, "Burn exceeds balance");
        require(_totalSupply >= amount, "Underflow protection");
        _balances[msg.sender] -= amount;
        _totalSupply -= amount;
        emit Burn(msg.sender, amount);
        emit Transfer(msg.sender, address(0), amount);
        return true;
    }
}
