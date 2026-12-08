package graphics;

import java.io.File;
import java.io.IOException;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.Font;

import java.awt.image.BufferedImage;
import java.awt.image.AffineTransformOp;
import java.awt.image.RescaleOp;
import java.awt.image.DataBuffer;

import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;

import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;

import javax.imageio.ImageIO;

public class Shapes
{
	public static BufferedImage createRect(int w, int h, Color colour, Color outColour, int outline)
	{
		BufferedImage b = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2d = (Graphics2D) b.createGraphics();
		
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setColor(colour);
		g2d.fillRect(0, 0, w, h);
		
		if(outline > 0)
		{
			g2d.setColor(outColour);
			g2d.setStroke(new BasicStroke((float) outline));
			g2d.drawRect(0, 0, w, h);
		}
		
		g2d.dispose();
		
		return b;
	}
	
	public static BufferedImage createOval(int w, int h, Color colour, Color outColour, int outline)
	{
		BufferedImage b = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2d = (Graphics2D) b.createGraphics();
		
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setColor(colour);
		g2d.fillOval(0, 0, w, h);
		
		if(outline > 0)
		{
			g2d.setColor(outColour);
			g2d.setStroke(new BasicStroke((float) outline));
			g2d.drawOval(0, 0, w, h);
		}
		
		g2d.dispose();
		
		return b;
	}
	
	public static BufferedImage createPoly(int[] x, int[] y, Color colour, Color outColour, int outline)
	{
		int w = 0;
		int h = 0;
		
		for(int i = 0; i < x.length; i += 1)
		{
			if(x[i] > w)
				w = x[i];
			
			if(y[i] > h)
				h = y[i];
		}

		BufferedImage b = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2d = (Graphics2D) b.createGraphics();
		
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setColor(colour);
		g2d.fillPolygon(x, y, x.length);
		
		if(outline > 0)
		{
			g2d.setColor(outColour);
			g2d.setStroke(new BasicStroke((float) outline));
			g2d.drawPolygon(x, y, x.length);
		}
		
		g2d.dispose();
		
		return b;
	}
	
	public static BufferedImage combineImages(BufferedImage[] images, int[] x, int[] y)
	{
		int w = 0;
		int h = 0;
		
		for(int i = 0; i < x.length; i += 1)
		{
			int iw = images[i].getWidth() + x[i];
			int ih = images[i].getHeight() + y[i];
			
			w = Math.max(w, iw);
			h = Math.max(h, ih);
		}
		
		BufferedImage b = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2d = (Graphics2D) b.createGraphics();
		
		for(int i = 0; i < x.length; i += 1)
		{
			g2d.drawImage(images[i], x[i], y[i], null);
		}
		
		g2d.dispose();
		
		return b;
	}
	
	public static BufferedImage rotateImage(BufferedImage image, double rotation)
	{
		final double radians = Math.toRadians(rotation);
		int oWidth = image.getWidth();
		int oHeight = image.getHeight();
		double sine = Math.abs(Math.sin(radians));
		double cosine = Math.abs(Math.cos(radians));
		
		int nWidth = (int) Math.floor(oWidth * cosine + oHeight * sine);
		int nHeight = (int) Math.floor(oHeight * cosine + oWidth * sine);
		
		BufferedImage b = new BufferedImage(nWidth, nHeight, image.getType());
		Graphics2D g2d = (Graphics2D) b.createGraphics();
		
		g2d.translate(nWidth / 2, nHeight / 2);
		g2d.rotate(radians);
		g2d.translate(-oWidth / 2, -oHeight / 2);
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.drawImage(image, 0, 0, null);
		
		g2d.dispose();
		
		return b;
	}
	
	public static BufferedImage scaleImage(BufferedImage image, double multiplier)
	{
		BufferedImage b = new BufferedImage((int) (image.getWidth() * multiplier), (int) (image.getHeight() * multiplier), image.getType());
		Graphics2D g2d = (Graphics2D) b.createGraphics();
		
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g2d.drawImage(image, 0, 0, b.getWidth(), b.getHeight(), null);
		
		g2d.dispose();
		
		return b;
	}
	
	public static BufferedImage resizeImage(BufferedImage image, int w, int h)
	{
		BufferedImage b = new BufferedImage(w, h, image.getType());
		Graphics2D g2d = (Graphics2D) b.createGraphics();
		
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g2d.drawImage(image, 0, 0, w, h, null);
		
		g2d.dispose();
		
		return b;
	}
	
	public static BufferedImage loadImage(String dir)
	{
		try
		{
			File imageFile = new File(dir);
			BufferedImage b = ImageIO.read(imageFile);
			
			return b;
		}
		catch(IOException e){}
		
		return null;
	}
	
	public static BufferedImage createString(String string, Font font, Color color)
	{
		TextLayout stringLayout = new TextLayout(string, font, new FontRenderContext(new AffineTransform(), true, true));
		Rectangle2D stringBounds = stringLayout.getBounds();
		
		BufferedImage b = new BufferedImage((int) stringBounds.getWidth(), (int) stringBounds.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2d = (Graphics2D) b.createGraphics();
		
		g2d.setColor(color);
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setFont(font);
		g2d.drawString(string, (int) -stringBounds.getX(), (int) -stringBounds.getY());
		
		
		g2d.dispose();
		
		return b;
	}
	
	public static BufferedImage brightenImage(BufferedImage original, float scaleFactor, float offset)
	{
		BufferedImage brightened = new BufferedImage(original.getWidth(), original.getHeight(), original.getType());
		RescaleOp rescaleOp = new RescaleOp(scaleFactor, offset, null);
		rescaleOp.filter(original, brightened);
		
		return brightened;
	}
	
	public static BufferedImage setAlpha(BufferedImage original, int alpha)
	{
		BufferedImage b = new BufferedImage(original.getWidth(), original.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2d = (Graphics2D) b.createGraphics();
		g2d.drawImage(original, 0, 0, null);
		DataBuffer buffer = b.getAlphaRaster().getDataBuffer();
		
		for(int i = 0; i < buffer.getSize(); i += 1)
		{
			buffer.setElem(i, (alpha << 24) + (buffer.getElem(i) & 0x00FFFFFF));
		}
		
		return b;
	}
	
	public static BufferedImage flipVertically(BufferedImage original)
	{
		AffineTransform transform = AffineTransform.getScaleInstance(1, -1);
		transform.translate(0, -original.getHeight());
		
		AffineTransformOp op = new AffineTransformOp(transform, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
		
		return op.filter(original, null);
	}
}