.data
contador: .word 0

.text
call main
li a7, 10
ecall

cuadrado:
addi sp, sp, -16
sw ra, 12(sp)
sw s0, 8(sp)
addi s0, sp, 16
sw a0, -12(s0)
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -12(s0)
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
mul a0, t0, t1
j cuadrado_end_0
cuadrado_end_0:
lw ra, -4(s0)
mv t0, s0
lw s0, -8(s0)
mv sp, t0
ret

maximo:
addi sp, sp, -16
sw ra, 12(sp)
sw s0, 8(sp)
addi s0, sp, 16
sw a0, -12(s0)
sw a1, -16(s0)
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -16(s0)
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
slt a0, t1, t0
beqz a0, else_2
lw a0, -12(s0)
j maximo_end_1
else_2:
lw a0, -16(s0)
j maximo_end_1
maximo_end_1:
lw ra, -4(s0)
mv t0, s0
lw s0, -8(s0)
mv sp, t0
ret

anota:
addi sp, sp, -16
sw ra, 12(sp)
sw s0, 8(sp)
addi s0, sp, 16
la t0, contador
lw a0, 0(t0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
add a0, t0, t1
la t0, contador
sw a0, 0(t0)
anota_end_4:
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
li a0, 0
la t0, contador
sw a0, 0(t0)
li a0, 7
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 0(sp)
addi sp, sp, 4
call cuadrado
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
li a0, 3
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 0(sp)
addi sp, sp, 4
call cuadrado
addi sp, sp, -4
sw a0, 0(sp)
li a0, 8
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 4(sp)
lw a1, 0(sp)
addi sp, sp, 8
call maximo
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
call anota
call anota
la t0, contador
lw a0, 0(t0)
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
main_end_5:
lw ra, -4(s0)
mv t0, s0
lw s0, -8(s0)
mv sp, t0
ret

