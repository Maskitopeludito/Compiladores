.data

.text
call main
li a7, 10
ecall

clasifica:
addi sp, sp, -16
sw ra, 12(sp)
sw s0, 8(sp)
addi s0, sp, 16
sw a0, -12(s0)
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 10
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
slt a0, t0, t1
beqz a0, else_1
lw a0, -12(s0)
addi sp, sp, -4
sw a0, 0(sp)
li a0, 5
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
slt a0, t0, t1
beqz a0, else_3
li a0, 1
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
j endif_4
else_3:
li a0, 2
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
endif_4:
j endif_2
else_1:
li a0, 3
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
endif_2:
clasifica_end_0:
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
li a0, 3
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 0(sp)
addi sp, sp, 4
call clasifica
li a0, 7
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 0(sp)
addi sp, sp, 4
call clasifica
li a0, 12
addi sp, sp, -4
sw a0, 0(sp)
lw a0, 0(sp)
addi sp, sp, 4
call clasifica
li a0, 0
addi sp, sp, -4
sw a0, 0(sp)
li a0, 1
mv t1, a0
lw t0, 0(sp)
addi sp, sp, 4
sub a0, t0, t1
seqz a0, a0
beqz a0, else_6
li a0, 9
li a7, 1
ecall
li a0, 10
li a7, 11
ecall
else_6:
li a0, 4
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

