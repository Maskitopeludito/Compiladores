.data

.text
call main
li a7, 10
ecall

factorial:
addi sp, sp, -16
sw ra, 12(sp)
sw s0, 8(sp)
addi s0, sp, 16
sw a0, -12(s0)
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
slt a0, t1, t0
xori a0, a0, 1
beqz a0, else_1
li a0, 1
j factorial_end_0
else_1:
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
sub a0, t0, t1
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 0(sp)
addi sp, sp, 4
call factorial
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
mul a0, t0, t1
j factorial_end_0
factorial_end_0:
lw ra, -4(s0)
mv t0, s0
lw s0, -8(s0)
mv sp, t0
ret

mcd:
addi sp, sp, -16
sw ra, 12(sp)
sw s0, 8(sp)
addi s0, sp, 16
sw a0, -12(s0)
sw a1, -16(s0)
lw a0, -16(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 0
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
sub a0, t0, t1
seqz a0, a0
beqz a0, else_4
lw a0, -12(s0)
j mcd_end_3
j endif_5
else_4:
lw a0, -16(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -16(s0)
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
div a0, t0, t1
addi sp, sp, -4
sw a0, 0(sp)
lw a0, -16(s0)
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
mul a0, t0, t1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
sub a0, t0, t1
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 4(sp)
lw a1, 0(sp)
addi sp, sp, 8
call mcd
j mcd_end_3
endif_5:
mcd_end_3:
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
li a0, 5
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 0(sp)
addi sp, sp, 4
call factorial
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
li a0, 48
addi sp, sp, -4
sw a0, 0(sp)
li a0, 18
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 4(sp)
lw a1, 0(sp)
addi sp, sp, 8
call mcd
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
li a0, 4
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 0(sp)
addi sp, sp, 4
call factorial
addi sp, sp, -4
sw a0, 0(sp)
li a0, 9
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 4(sp)
lw a1, 0(sp)
addi sp, sp, 8
call mcd
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
main_end_6:
lw ra, -4(s0)
mv t0, s0
lw s0, -8(s0)
mv sp, t0
ret

