.data
v: .zero 32

.text
call main
li a7, 10
ecall

intercambia:
addi sp, sp, -32
sw ra, 28(sp)
sw s0, 24(sp)
addi s0, sp, 32
sw a0, -12(s0)
sw a1, -16(s0)
sw a2, -20(s0)
lw a0, -16(s0)
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
lw t0, -12(s0)
add t0, t0, t1
lw a0, 0(t0)
sw a0, -24(s0)
lw a0, -20(s0)
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
lw t0, -12(s0)
add t0, t0, t1
lw a0, 0(t0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -16(s0)
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
lw t0, -12(s0)
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
lw a0, -24(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -20(s0)
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
lw t0, -12(s0)
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
intercambia_end_0:
lw ra, -4(s0)
mv t0, s0
lw s0, -8(s0)
mv sp, t0
ret

ordena:
addi sp, sp, -32
sw ra, 28(sp)
sw s0, 24(sp)
addi s0, sp, 32
sw a0, -12(s0)
sw a1, -16(s0)
li a0, 0
sw a0, -20(s0)
while_start_2:
lw a0, -20(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -16(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
sub a0, t0, t1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
slt a0, t0, t1
beqz a0, while_end_3
li a0, 0
sw a0, -24(s0)
while_start_4:
lw a0, -24(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -16(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
sub a0, t0, t1
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -20(s0)
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
sub a0, t0, t1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
slt a0, t0, t1
beqz a0, while_end_5
lw a0, -24(s0)
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
lw t0, -12(s0)
add t0, t0, t1
lw a0, 0(t0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -24(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
add a0, t0, t1
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
lw t0, -12(s0)
add t0, t0, t1
lw a0, 0(t0)
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
slt a0, t1, t0
beqz a0, else_6
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -24(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -24(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
add a0, t0, t1
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 8(sp)
lw a1, 4(sp)
lw a2, 0(sp)
addi sp, sp, 12
call intercambia
else_6:
lw a0, -24(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
add a0, t0, t1
sw a0, -24(s0)
j while_start_4
while_end_5:
lw a0, -20(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
add a0, t0, t1
sw a0, -20(s0)
j while_start_2
while_end_3:
ordena_end_1:
lw ra, -4(s0)
mv t0, s0
lw s0, -8(s0)
mv sp, t0
ret

main:
addi sp, sp, -16
sw ra, 12(sp)
sw s0, 8(sp)
addi s0, sp, 16
li a0, 42
addi sp, sp, -4
sw a0, 0(sp)
li a0, 0
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, v
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
li a0, 7
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, v
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
li a0, 19
addi sp, sp, -4
sw a0, 0(sp)
li a0, 2
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, v
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
li a0, 3
addi sp, sp, -4
sw a0, 0(sp)
li a0, 3
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, v
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
li a0, 25
addi sp, sp, -4
sw a0, 0(sp)
li a0, 4
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, v
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
li a0, 11
addi sp, sp, -4
sw a0, 0(sp)
li a0, 5
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, v
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
li a0, 30
addi sp, sp, -4
sw a0, 0(sp)
li a0, 6
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, v
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
li a0, 1
addi sp, sp, -4
sw a0, 0(sp)
li a0, 7
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, v
add t0, t0, t1
lw a0, 0(sp)
addi sp, sp, 4
sw a0, 0(t0)
la a0, v
addi sp, sp, -4
sw a0, 0(sp)
li a0, 8
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 4(sp)
lw a1, 0(sp)
addi sp, sp, 8
call ordena
li a0, 0
sw a0, -12(s0)
while_start_9:
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 8
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
slt a0, t0, t1
beqz a0, while_end_10
lw a0, -12(s0)
blt a0, zero, _error_indice_negativo
slli t1, a0, 2
la t0, v
add t0, t0, t1
lw a0, 0(t0)
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
add a0, t0, t1
sw a0, -12(s0)
j while_start_9
while_end_10:
main_end_8:
lw ra, -4(s0)
mv t0, s0
lw s0, -8(s0)
mv sp, t0
ret

_error_indice_negativo:
li a0, 1
li a7, 93
ecall
