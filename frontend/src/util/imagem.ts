/**
 * Reduz uma imagem para caber em `ladoMaximo` px, sem cortar, em WebP (ou JPEG, se o navegador não fizer WebP).
 * @param soJpeg para o mapa: o servidor precisa abrir a imagem, e ele não abre WebP
 */
export async function reduzirImagem(arquivo: Blob, ladoMaximo: number, soJpeg = false): Promise<Blob> {
  const bitmap = await createImageBitmap(arquivo)
  const escala = Math.min(1, ladoMaximo / Math.max(bitmap.width, bitmap.height))
  const tela = document.createElement('canvas')
  tela.width = Math.max(1, Math.round(bitmap.width * escala))
  tela.height = Math.max(1, Math.round(bitmap.height * escala))
  const desenho = tela.getContext('2d')
  if (!desenho) throw new Error('sem canvas')
  desenho.drawImage(bitmap, 0, 0, tela.width, tela.height)
  bitmap.close()
  const emTipo = (tipo: string) => new Promise<Blob | null>((resolver) => tela.toBlob(resolver, tipo, 0.8))
  const webp = soJpeg ? null : await emTipo('image/webp')
  if (webp && webp.type === 'image/webp') return webp
  const jpeg = await emTipo('image/jpeg')
  if (!jpeg) throw new Error('não reduziu')
  return jpeg
}
