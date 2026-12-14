.data
datos: .zero 20

.text
call main
li a7, 10
ecall

suma:
addi sp, sp, -32
sw ra, 28(sp)
sw s0, 24(sp)
addi s0, sp, 32
sw a0, -12(s0)
sw a1, -16(s0)
li a0, 0
sw a0, -20(s0)
li a0, 0
sw a0, -24(s0)
while_start_1:
lw a0, -20(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -16(s0)
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
slt a0, t0, t1
beqz a0, while_end_2
lw a0, -24(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -20(s0)
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
lw t0, -12(s0)
add t0, t0, t1
lw a0, 0(t0)
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
add a0, t0, t1
sw a0, -24(s0)
lw a0, -20(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
add a0, t0, t1
sw a0, -20(s0)
j while_start_1
while_end_2:
lw a0, -24(s0)
j suma_end_0
suma_end_0:
lw ra, -4(s0)
mv t0, s0
lw s0, -8(s0)
mv sp, t0
ret

main:
addi sp, sp, -32
sw ra, 28(sp)
sw s0, 24(sp)
addi s0, sp, 32
li a0, 0
sw a0, -32(s0)
while_start_4:
lw a0, -32(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 5
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
slt a0, t0, t1
beqz a0, while_end_5
lw a0, -32(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -32(s0)
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
mul a0, t0, t1
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -32(s0)
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, datos
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
lw a0, -32(s0)
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, datos
add t0, t0, t1
lw a0, 0(t0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
add a0, t0, t1
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -32(s0)
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
addi t0, s0, -28
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
lw a0, -32(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
add a0, t0, t1
sw a0, -32(s0)
j while_start_4
while_end_5:
la a0, datos
addi sp, sp, -4
sw a0, 0(sp)
li a0, 5
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 4(sp)
lw a1, 0(sp)
addi sp, sp, 8
call suma
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
addi a0, s0, -28
addi sp, sp, -4
sw a0, 0(sp)
li a0, 5
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 4(sp)
lw a1, 0(sp)
addi sp, sp, 8
call suma
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
li a0, 1
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
addi t0, s0, -28
add t0, t0, t1
lw a0, 0(t0)
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, datos
add t0, t0, t1
lw a0, 0(t0)
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
main_end_3:
lw ra, -4(s0)
mv t0, s0
lw s0, -8(s0)
mv sp, t0
ret

_error_indice_negativo:
li a0, 1
li a7, 93
ecall
