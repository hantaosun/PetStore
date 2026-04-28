/**
 * Mock data for frontend development without a backend
 * Based on jpetstore SQL data
 */
import { parseProductImage, parseProductDesc } from './helpers'

export const mockCategories = [
  {
    catid: 'FISH',
    name: 'Fish',
    nameZh: '鱼类',
    descn: '<image src="../images/fish_icon.gif"><font size="5" color="blue"> Fish</font>',
    bannername: '<image src="../images/banner_fish.gif">',
    image: 'https://images.unsplash.com/photo-1544552866-d3ed42536cfd?w=600&auto=format&fit=crop'
  },
  {
    catid: 'DOGS',
    name: 'Dogs',
    nameZh: '狗狗',
    descn: '<image src="../images/dogs_icon.gif"><font size="5" color="blue"> Dogs</font>',
    bannername: '<image src="../images/banner_dogs.gif">',
    image: 'https://images.unsplash.com/photo-1552053831-71594a27632d?w=600&auto=format&fit=crop'
  },
  {
    catid: 'CATS',
    name: 'Cats',
    nameZh: '猫咪',
    descn: '<image src="../images/cats_icon.gif"><font size="5" color="blue"> Cats</font>',
    bannername: '<image src="../images/banner_cats.gif">',
    image: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=600&auto=format&fit=crop'
  },
  {
    catid: 'BIRDS',
    name: 'Birds',
    nameZh: '鸟类',
    descn: '<image src="../images/birds_icon.gif"><font size="5" color="blue"> Birds</font>',
    bannername: '<image src="../images/banner_birds.gif">',
    image: 'https://images.unsplash.com/photo-1452570053594-1b985d6ea890?w=600&auto=format&fit=crop'
  },
  {
    catid: 'REPTILES',
    name: 'Reptiles',
    nameZh: '爬行动物',
    descn: '<image src="../images/reptiles_icon.gif"><font size="5" color="blue"> Reptiles</font>',
    bannername: '<image src="../images/banner_reptiles.gif">',
    image: 'https://images.unsplash.com/photo-1585487000160-6ebcfceb0d03?w=600&auto=format&fit=crop'
  }
]

export const mockProducts = [
  // FISH
  { productid: 'FI-SW-01', category: 'FISH', name: 'Angelfish',      descn: '<image src="../images/fish1.jpg">Salt Water fish from Australia',   image: 'https://images.unsplash.com/photo-1544552866-d3ed42536cfd?w=600&auto=format&fit=crop' },
  { productid: 'FI-SW-02', category: 'FISH', name: 'Tiger Shark',    descn: '<image src="../images/fish4.gif">Salt Water fish from Australia',   image: 'https://images.unsplash.com/photo-1559827291-72ee739d0d9a?w=600&auto=format&fit=crop' },
  { productid: 'FI-FW-01', category: 'FISH', name: 'Koi',            descn: '<image src="../images/fish3.gif">Fresh Water fish from Japan',      image: 'https://images.unsplash.com/photo-1619944641317-fe8e4e7fb93e?w=600&auto=format&fit=crop' },
  { productid: 'FI-FW-02', category: 'FISH', name: 'Goldfish',       descn: '<image src="../images/fish2.gif">Fresh Water fish from China',      image: 'https://images.unsplash.com/photo-1578507065211-1c4e99a5fd24?w=600&auto=format&fit=crop' },
  // DOGS
  { productid: 'K9-BD-01', category: 'DOGS', name: 'Bulldog',             descn: '<image src="../images/dog2.gif">Friendly dog from England',       image: 'https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?w=600&auto=format&fit=crop' },
  { productid: 'K9-CW-01', category: 'DOGS', name: 'Chihuahua',           descn: '<image src="../images/dog4.gif">Great companion dog',            image: 'https://images.unsplash.com/photo-1587300003388-59208cc962cb?w=600&auto=format&fit=crop' },
  { productid: 'K9-DL-01', category: 'DOGS', name: 'Dalmation',           descn: '<image src="../images/dog5.gif">Great dog for a Fire Station',   image: 'https://images.unsplash.com/photo-1518715303843-586e350a49e0?w=600&auto=format&fit=crop' },
  { productid: 'K9-PO-02', category: 'DOGS', name: 'Poodle',              descn: '<image src="../images/dog6.gif">Cute dog from France',           image: 'https://images.unsplash.com/photo-1560807707-8cc77767d783?w=600&auto=format&fit=crop' },
  { productid: 'K9-RT-01', category: 'DOGS', name: 'Golden Retriever',    descn: '<image src="../images/dog1.gif">Great family dog',              image: 'https://images.unsplash.com/photo-1552053831-71594a27632d?w=600&auto=format&fit=crop' },
  { productid: 'K9-RT-02', category: 'DOGS', name: 'Labrador Retriever',  descn: '<image src="../images/dog5.gif">Great hunting dog',             image: 'https://images.unsplash.com/photo-1561037404-61cd46aa615b?w=600&auto=format&fit=crop' },
  // CATS
  { productid: 'FL-DLH-02', category: 'CATS', name: 'Persian', descn: '<image src="../images/cat1.gif">Friendly house cat, doubles as a princess', image: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=600&auto=format&fit=crop' },
  { productid: 'FL-DSH-01', category: 'CATS', name: 'Manx',    descn: '<image src="../images/cat3.gif">Great for reducing mouse populations',       image: 'https://images.unsplash.com/photo-1533743983669-94fa5c4338ec?w=600&auto=format&fit=crop' },
  // BIRDS
  { productid: 'AV-CB-01', category: 'BIRDS', name: 'Amazon Parrot', descn: '<image src="../images/bird4.gif">Great companion for up to 75 years', image: 'https://images.unsplash.com/photo-1552728089-57bdde30beb3?w=600&auto=format&fit=crop' },
  { productid: 'AV-SB-02', category: 'BIRDS', name: 'Finch',         descn: '<image src="../images/bird1.gif">Great stress reliever',              image: 'https://images.unsplash.com/photo-1444464666168-49d633b86797?w=600&auto=format&fit=crop' },
  // REPTILES
  { productid: 'RP-LI-02', category: 'REPTILES', name: 'Iguana',       descn: '<image src="../images/lizard2.gif">Friendly green friend',    image: 'https://images.unsplash.com/photo-1585487000160-6ebcfceb0d03?w=600&auto=format&fit=crop' },
  { productid: 'RP-SN-01', category: 'REPTILES', name: 'Rattlesnake',  descn: '<image src="../images/lizard3.gif">Doubles as a watch dog',   image: 'https://images.unsplash.com/photo-1530026186672-2cd00ffc50fe?w=600&auto=format&fit=crop' },
]

export const mockItems = [
  { itemid: 'EST-1',  productid: 'FI-SW-01', listprice: 16.50, unitcost: 10.00, supplier: 1, status: 'P', attr1: 'Large' },
  { itemid: 'EST-2',  productid: 'FI-SW-01', listprice: 16.50, unitcost: 10.00, supplier: 1, status: 'P', attr1: 'Small' },
  { itemid: 'EST-3',  productid: 'FI-SW-02', listprice: 18.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Toothless' },
  { itemid: 'EST-4',  productid: 'FI-FW-01', listprice: 18.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Spotted' },
  { itemid: 'EST-5',  productid: 'FI-FW-01', listprice: 18.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Spotless' },
  { itemid: 'EST-6',  productid: 'K9-BD-01', listprice: 18.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Male Adult' },
  { itemid: 'EST-7',  productid: 'K9-BD-01', listprice: 18.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Female Puppy' },
  { itemid: 'EST-8',  productid: 'K9-PO-02', listprice: 18.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Male Puppy' },
  { itemid: 'EST-9',  productid: 'K9-DL-01', listprice: 18.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Spotless Male Puppy' },
  { itemid: 'EST-10', productid: 'K9-DL-01', listprice: 18.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Spotted Adult Female' },
  { itemid: 'EST-11', productid: 'RP-SN-01', listprice: 18.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Venomless' },
  { itemid: 'EST-12', productid: 'RP-SN-01', listprice: 18.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Rattleless' },
  { itemid: 'EST-13', productid: 'RP-LI-02', listprice: 18.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Green Adult' },
  { itemid: 'EST-14', productid: 'FL-DSH-01',listprice: 58.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Tailless' },
  { itemid: 'EST-15', productid: 'FL-DSH-01',listprice: 23.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'With tail' },
  { itemid: 'EST-16', productid: 'FL-DLH-02',listprice: 93.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Adult Female' },
  { itemid: 'EST-17', productid: 'FL-DLH-02',listprice: 93.50, unitcost: 12.00, supplier: 1, status: 'P', attr1: 'Adult Male' },
  { itemid: 'EST-18', productid: 'AV-CB-01', listprice: 193.50,unitcost: 92.00, supplier: 1, status: 'P', attr1: 'Adult Male' },
  { itemid: 'EST-19', productid: 'AV-SB-02', listprice: 15.50, unitcost: 2.00,  supplier: 1, status: 'P', attr1: 'Adult Male' },
  { itemid: 'EST-20', productid: 'FI-FW-02', listprice: 5.50,  unitcost: 2.00,  supplier: 1, status: 'P', attr1: 'Adult Male' },
  { itemid: 'EST-21', productid: 'FI-FW-02', listprice: 5.29,  unitcost: 1.00,  supplier: 1, status: 'P', attr1: 'Adult Female' },
  { itemid: 'EST-22', productid: 'K9-RT-02', listprice: 135.50,unitcost: 100.00,supplier: 1, status: 'P', attr1: 'Adult Male' },
  { itemid: 'EST-23', productid: 'K9-RT-02', listprice: 145.49,unitcost: 100.00,supplier: 1, status: 'P', attr1: 'Adult Female' },
  { itemid: 'EST-24', productid: 'K9-RT-02', listprice: 255.50,unitcost: 92.00, supplier: 1, status: 'P', attr1: 'Adult Male' },
  { itemid: 'EST-25', productid: 'K9-RT-02', listprice: 325.29,unitcost: 90.00, supplier: 1, status: 'P', attr1: 'Adult Female' },
  { itemid: 'EST-26', productid: 'K9-CW-01', listprice: 125.50,unitcost: 92.00, supplier: 1, status: 'P', attr1: 'Adult Male' },
  { itemid: 'EST-27', productid: 'K9-CW-01', listprice: 155.29,unitcost: 90.00, supplier: 1, status: 'P', attr1: 'Adult Female' },
  { itemid: 'EST-28', productid: 'K9-RT-01', listprice: 155.29,unitcost: 90.00, supplier: 1, status: 'P', attr1: 'Adult Female' },
]

// Simulate async API delay
const delay = (ms = 300) => new Promise(resolve => setTimeout(resolve, ms))

export const mockApi = {
  async getCategories() {
    await delay()
    return { data: mockCategories }
  },

  async getCategoryById(catid) {
    await delay()
    const cat = mockCategories.find(c => c.catid === catid)
    return { data: cat }
  },

  async getProductsByCategory(catid) {
    await delay()
    const products = mockProducts
      .filter(p => p.category === catid)
      .map(p => ({
        ...p,
        desc: parseProductDesc(p.descn),
        items: mockItems.filter(i => i.productid === p.productid)
          .map(item => ({ ...item, inventory: 10000 }))
      }))
    return { data: { content: products, totalElements: products.length, totalPages: 1 } }
  },

  async getProductById(productid) {
    await delay()
    const product = mockProducts.find(p => p.productid === productid)
    if (!product) return null
    const items = mockItems
      .filter(i => i.productid === productid)
      .map(item => ({ ...item, inventory: 10000 }))
    return {
      data: {
        ...product,
        desc: parseProductDesc(product.descn),
        items
      }
    }
  },

  async searchProducts(keyword) {
    await delay()
    const kw = keyword.toLowerCase()
    const products = mockProducts
      .filter(p =>
        p.name.toLowerCase().includes(kw) ||
        parseProductDesc(p.descn).toLowerCase().includes(kw)
      )
      .map(p => ({
        ...p,
        desc: parseProductDesc(p.descn),
        items: mockItems.filter(i => i.productid === p.productid)
      }))
    return { data: { content: products, totalElements: products.length, totalPages: 1 } }
  },

  async getAllProducts() {
    await delay()
    const products = mockProducts.map(p => ({
      ...p,
      desc: parseProductDesc(p.descn),
      items: mockItems.filter(i => i.productid === p.productid)
    }))
    return { data: { content: products, totalElements: products.length, totalPages: 1 } }
  }
}
