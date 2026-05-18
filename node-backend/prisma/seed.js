const { PrismaClient } = require('@prisma/client');
const bcrypt = require('bcryptjs');

const prisma = new PrismaClient();

async function main() {
  console.log('🌱 Seeding database...');

  // Create a default demo user
  const hashedPassword = await bcrypt.hash('password123', 12);

  const user = await prisma.user.upsert({
    where: { email: 'demo@expensewise.com' },
    update: {},
    create: {
      username: 'demo_user',
      email: 'demo@expensewise.com',
      password: hashedPassword,
    },
  });

  console.log(`✅ Created user: ${user.email}`);

  // Create default categories for the demo user
  const defaultCategories = [
    { name: 'Salary',        type: 'income',  icon: 'ic_income',         color: '#4CAF50' },
    { name: 'Freelance',     type: 'income',  icon: 'ic_income',         color: '#8BC34A' },
    { name: 'Food',          type: 'expense', icon: 'ic_food',           color: '#F44336' },
    { name: 'Rent',          type: 'expense', icon: 'ic_home',           color: '#2196F3' },
    { name: 'Transport',     type: 'expense', icon: 'ic_transport',      color: '#FF9800' },
    { name: 'Entertainment', type: 'expense', icon: 'ic_entertainment',  color: '#9C27B0' },
    { name: 'Healthcare',    type: 'expense', icon: 'ic_health',         color: '#E91E63' },
    { name: 'Shopping',      type: 'expense', icon: 'ic_shopping',       color: '#FF5722' },
  ];

  for (const cat of defaultCategories) {
    await prisma.category.upsert({
      where: {
        id: (await prisma.category.findFirst({
          where: { name: cat.name, user_id: user.id },
        }))?.id ?? 0,
      },
      update: {},
      create: {
        name: cat.name,
        type: cat.type,
        user_id: user.id,
        icon: cat.icon,
        color: cat.color,
      },
    });
  }

  console.log(`✅ Created ${defaultCategories.length} default categories`);
  console.log('\n🎉 Seeding complete!');
  console.log('   Demo credentials: demo@expensewise.com / password123');
}

main()
  .catch((e) => {
    console.error('❌ Seeding failed:', e);
    process.exit(1);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
