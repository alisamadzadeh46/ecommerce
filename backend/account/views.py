from drf_spectacular.utils import extend_schema
from rest_framework import status
from rest_framework.generics import ListAPIView, ListCreateAPIView, RetrieveUpdateDestroyAPIView, get_object_or_404
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from rest_framework.views import APIView

from home.models import Comment, Product
from home.serializer import CommentSerializer

from .models import Address, Favorite
from .serializer import AddressSerializer, FavoriteSerializer


class AddFavorite(APIView):
    permission_classes = [IsAuthenticated]

    @extend_schema(request=None, responses={200: FavoriteSerializer, 201: FavoriteSerializer})
    def post(self, request, pk):
        product = get_object_or_404(Product.objects.available(), pk=pk)
        favorite, created = Favorite.objects.get_or_create(user=request.user, product=product)
        return Response(
            FavoriteSerializer(favorite, context={'request': request}).data,
            status=status.HTTP_201_CREATED if created else status.HTTP_200_OK,
        )

    @extend_schema(responses={204: None})
    def delete(self, request, pk):
        Favorite.objects.filter(user=request.user, product=pk).delete()
        return Response(status=status.HTTP_204_NO_CONTENT)


class ListFavorite(ListAPIView):
    queryset = Favorite.objects.all()
    permission_classes = [IsAuthenticated]
    serializer_class = FavoriteSerializer

    def get_queryset(self):
        return (super().get_queryset().filter(user=self.request.user, product__in=Product.objects.available())
                .select_related('product').prefetch_related('product__children'))


class ListComment(ListAPIView):
    """All comments of the user, with the ones that are not approved yet."""
    queryset = Comment.objects.select_related('user', 'product')
    permission_classes = [IsAuthenticated]
    serializer_class = CommentSerializer

    def get_queryset(self):
        return super().get_queryset().filter(user=self.request.user)


class AddressMixin:
    queryset = Address.objects.all()
    permission_classes = [IsAuthenticated]
    serializer_class = AddressSerializer

    def get_queryset(self):
        return super().get_queryset().filter(user=self.request.user)


class ListAddress(AddressMixin, ListCreateAPIView):
    def perform_create(self, serializer):
        serializer.save(user=self.request.user)


class DetailAddress(AddressMixin, RetrieveUpdateDestroyAPIView):
    pass
